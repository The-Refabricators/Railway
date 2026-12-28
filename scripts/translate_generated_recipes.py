#!/usr/bin/env python3
"""Translate Railway's generated NeoForge/Create-6.0.10 recipe JSON to Fabric/Create-6.0.0.0."""

from __future__ import annotations

import json
import sys
from pathlib import Path

DROPLETS_PER_MB = 81

COMPAT_MOD_BY_TRACK_PREFIX = {
    "track_byg_": "byg",
    "track_biomesoplenty_": "biomesoplenty",
    "track_blue_skies_": "blue_skies",
    "track_twilightforest_": "twilightforest",
    "track_tfc_": "tfc",
    "track_natures_spirit_": "natures_spirit",
    "track_create_dd_": "create_dd",
    "track_quark_": "quark",
    "track_hexcasting_": "hexcasting",
}


def convert_condition(condition: dict) -> dict:
    if condition.get("type") == "neoforge:mod_loaded":
        return {
            "condition": "fabric:all_mods_loaded",
            "values": [condition["modid"]],
        }
    raise ValueError(f"Unsupported NeoForge condition: {condition!r}")


def convert_ingredient(ingredient):
    if isinstance(ingredient, list):
        return [convert_ingredient(item) for item in ingredient]
    if not isinstance(ingredient, dict):
        return ingredient

    kind = ingredient.get("type")
    if kind == "neoforge:components":
        fluid = ingredient.get("fluids", ingredient.get("fluid"))
        if isinstance(fluid, list):
            raise ValueError(f"Unexpected fluid list in fluid ingredient: {ingredient!r}")
        converted = {"type": "fluid_stack", "fluid": fluid}
        if ingredient.get("components"):
            converted["components"] = ingredient["components"]
        converted["amount"] = ingredient["amount"] * DROPLETS_PER_MB
        return converted
    if kind in ("neoforge:tag", "neoforge:fluid_tag"):
        tag = ingredient.get("tag", ingredient.get("fluid_tag", ingredient.get("fluids")))
        return {"type": "fluid_tag", "fluid_tag": tag, "amount": ingredient["amount"] * DROPLETS_PER_MB}
    if kind in ("fluid_stack", "fluid_tag"):
        converted = dict(ingredient)
        converted["amount"] = ingredient["amount"] * DROPLETS_PER_MB
        return converted
    return ingredient


def convert_result(result):
    if not isinstance(result, dict):
        return result
    if "amount" in result and "id" in result:
        converted = {"fluid": result["id"]}
        if "components" in result:
            converted["components"] = result["components"]
        converted["amount"] = result["amount"] * DROPLETS_PER_MB
        return converted
    if "fluid" in result:
        converted = dict(result)
        converted["amount"] = result["amount"] * DROPLETS_PER_MB
        return converted
    if "item" in result:
        converted = dict(result)
        return converted
    if "id" in result:
        converted = {"item": {"id": result["id"]}}
        if "count" in result:
            converted["count"] = result["count"]
        if "chance" in result:
            converted["chance"] = result["chance"]
        return converted
    return result


def is_processing_recipe(recipe_type) -> bool:
    return isinstance(recipe_type, str) and recipe_type.startswith("create:") and recipe_type != "create:mechanical_crafting"


def convert_recipe(recipe: dict) -> dict:
    recipe_type = recipe.get("type")
    converted = {}
    for key, value in recipe.items():
        if key == "neoforge:conditions":
            converted["fabric:load_conditions"] = [convert_condition(condition) for condition in value]
        elif key == "ingredients" and is_processing_recipe(recipe_type):
            converted[key] = [convert_ingredient(ingredient) for ingredient in value]
        elif key == "results" and is_processing_recipe(recipe_type):
            converted[key] = [convert_result(result) for result in value]
        elif key == "ingredient" and recipe_type == "create:sequenced_assembly":
            converted[key] = convert_ingredient(value)
        elif key == "transitional_item" and recipe_type == "create:sequenced_assembly":
            converted[key] = convert_result(value)
        elif key == "sequence" and recipe_type == "create:sequenced_assembly":
            converted[key] = [convert_recipe(step) for step in value]
        else:
            converted[key] = value
    return converted


def convert_loot_table(table: dict, stem: str) -> dict:
    for prefix, mod_id in COMPAT_MOD_BY_TRACK_PREFIX.items():
        if stem.startswith(prefix):
            converted = dict(table)
            converted["fabric:load_conditions"] = [
                {"condition": "fabric:all_mods_loaded", "values": [mod_id]}
            ]
            return converted
    return table


def main() -> int:
    args = [arg for arg in sys.argv[1:] if arg != "--loot-only"]
    if len(args) != 1 or len(sys.argv) - 1 - len(args) > 1:
        print(f"Usage: {sys.argv[0]} <generated-resources-root> [--loot-only]", file=sys.stderr)
        return 2
    loot_only = "--loot-only" in sys.argv[1:]

    root = Path(args[0])
    recipe_root = root / "data" / "railways" / "recipe"
    files = sorted(recipe_root.rglob("*.json"))
    changed = 0
    if not loot_only:
        for path in files:
            original = json.loads(path.read_text())
            translated = convert_recipe(original) if isinstance(original, dict) else original
            if translated != original:
                path.write_text(json.dumps(translated, indent=2) + "\n")
                changed += 1
    loot_root = root / "data" / "railways" / "loot_table" / "blocks"
    loot_files = sorted(loot_root.rglob("*.json"))
    loot_changed = 0
    for path in loot_files:
        original = json.loads(path.read_text())
        translated = convert_loot_table(original, path.stem) if isinstance(original, dict) else original
        if translated != original:
            path.write_text(json.dumps(translated, indent=2) + "\n")
            loot_changed += 1
    print(f"Translated {changed} of {len(files)} recipe files in {recipe_root}")
    print(f"Conditioned {loot_changed} of {len(loot_files)} block loot tables in {loot_root}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
