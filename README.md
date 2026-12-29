<h1 align="center">
  <img src=".github/logo.png" alt="Create: Steam 'n' Rails Refabricated" width="220">
</h1>

<div align="center">

[![github](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/The-Refabricators/Railway)

![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)

![minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=flat-square)
![java](https://img.shields.io/badge/Java-21-orange?style=flat-square)

</div>

**Create: Steam 'n' Rails Refabricated** is an unofficial Fabric 1.21.1 port of
[Create: Steam 'n' Rails](https://github.com/Layers-of-Railways/Railway) 1.8.2 for
[Create Refabricated](https://github.com/The-Refabricators/Create) 6.0.0.0. It extends Create's
train and steam systems with custom track gauges and materials, monorails, semaphores, conductors,
custom bogeys, palettes and paint, fuel tanks, smokestacks and more.

## What is Create: Steam 'n' Rails Refabricated?

Steam 'n' Rails expands Create's railway and steam systems. Refabricated keeps the 1.8.2 content
set — custom tracks (wide gauge, narrow gauge, monorail, phantom tracks and compatibility wood
tracks), semaphores, conductors and spy possession, the bogey menu and custom bogeys, track casings,
palettes and paint, fuel tanks, smokestacks, train utilities, recipes, advancements and loot tables —
and runs it on Fabric API against Create Refabricated 6.0.0.0.

The mod id remains `railways`, and all block, item, fluid, entity, recipe and advancement ids are
unchanged from upstream.

## How do I use it?

1. Install **Minecraft 1.21.1**, **Fabric Loader 0.16.10+**, **Java 21**, **Fabric API 0.116.1+** and
   **Create Refabricated 6.0.0.0**.
2. Download `Steam_Rails-1.8.2+fabric-mc1.21.1.jar` from the
   [releases page](https://github.com/The-Refabricators/Railway/releases) (or build it from source)
   and put it in your `mods` folder.
3. That is enough to run the mod. MixinExtras and Fabric ASM are bundled inside the jar; Create
   Refabricated supplies Ponder, Flywheel, Registrate, Porting Lib and Forge Config API Port.
4. Railway configs are generated on first launch in `config/railways-client.toml`,
   `config/railways-common.toml` and `config/railways-server.toml`.

## Supported versions

| Minecraft | Fabric | Quilt |
| --- | :---: | :---: |
| 1.21.1 | ✅ | not tested |

Required mods: [Fabric API](https://modrinth.com/mod/fabric-api) `0.116.1+` and
[Create Refabricated](https://github.com/The-Refabricators/Create) `6.0.0.0`. Fresh Fabric worlds
and datapacks are supported; see [DIFFERENCES.md](DIFFERENCES.md) for port details and known
limitations.

## Optional integrations

| Mod | Version used in development | What it adds |
|---|---|---|
| EMI (Fabric) | 1.1.24+1.21.1 | Registers Railway's excluded tags and default EMI recipe entries |
| JEI (Fabric) | 19.21.0.247 | Included in dev runs for EMI's Jemi bridge and mixin audit; Create's JEI categories display Railway recipes |
| Simple Voice Chat | API 2.4.11 (compile only) | Positional audio for conductor spy possession when the mod is installed |
| Sable | 2.0.7 / companion 1.6.0 (compile only) | Compatibility for Sable sublevels and toolboxes when installed |
| Mod Menu | 11.0.3 | Mod list links/config entry point in dev runs |

Optional track-compatibility recipes and blocks are generated for **Biomes O' Plenty**, **Oh The
Biomes You'll Go (BYG)**, **Blue Skies**, **Twilight Forest**, **TerraFirmaCraft**, **Nature's
Spirit**, **Create: Dreams and Desires**, **Quark** and **Hex Casting**. They are gated with Fabric
`fabric:load_conditions` (`all_mods_loaded`) and activate only when the matching Fabric mod is
present. The compat data has been generated and validated at load time, but full gameplay testing
against every optional mod is not automated.

## Configuration

Config files are generated on first launch in `config/`:

- `railways-client.toml` — client rendering and UI options (semaphore rendering, smoke, dev cape,
  conductor spy shader, track overlay offsets, etc.)
- `railways-common.toml` — missing-track registration and datafixer options
- `railways-server.toml` — server gameplay options (coupler strictness, switches, fuel tanks, handcars,
  explosive track damage, creative train relocation, etc.)

They use the same Forge Config API Port TOML keys and defaults as upstream.

## Building from source

Requires JDK 21 and a Create Refabricated `6.0.0.0+mc1.21.1` (Create 6.0.10-based) jar. Gradle
resolves Create in the following order:

1. `-PcreateJar=/path/to/create-fabric-1.21.1-6.0.0.0+mc1.21.1.jar` (or `CREATE_JAR` env var),
2. a sibling checkout at `../create-refabricated/build/libs/create-fabric-1.21.1-6.0.0.0+mc1.21.1.jar`,
3. Maven Local / GitHub Packages (`com.simibubi.create:create-fabric-1.21.1:6.0.0.0+mc1.21.1` when
   `GITHUB_TOKEN` and `GITHUB_ACTOR` are set).

In GitHub Actions (`.github/workflows/build.yml` and `.github/workflows/release.yml`), CI checks out
and builds `The-Refabricators/Create` (`port/fabric/1.21.1`, cached by Create commit SHA), passes
the built jar via `-PcreateJar=...`, verifies the packaged Railway jar, and runs
`./scripts/run_server_smoke.sh` (production dedicated server boot with `-Drailways.force_mixin_audit=true`).

```bash
./gradlew :fabric:build
./scripts/run_server_smoke.sh
```

The local development jar is written to
`fabric/build/libs/Steam_Rails-1.8.2+fabric-mc1.21.1-local.jar`; release builds (`RELEASE_BUILD=true`)
produce `fabric/build/libs/Steam_Rails-1.8.2+fabric-mc1.21.1.jar`, which is attached to GitHub
release `v1.21.1-1.8.2`. The jar contains the common and Fabric code, resources, access wideners,
mixins and bundled MixinExtras/Fabric ASM.

Other useful Gradle tasks:

```bash
./gradlew :common:compileJava :fabric:compileJava   # compile without packaging
./gradlew :fabric:runDatagen                       # regenerate recipes, tags, loot tables and models
./gradlew :fabric:runClient                        # dev client
./gradlew :fabric:runServer                        # dev dedicated server
```

The dev run directory is `fabric/run/`. The dev runtime includes EMI, JEI and Mod Menu.

### Data generation

Datagen uses Fabric's data generation API (`fabric-data-generation-api-v1`). The entrypoint is
`com.railwayteam.railways.fabric.RailwaysDataFabric`, registered under `fabric-datagen` in
`fabric.mod.json`.

```bash
./gradlew :fabric:runDatagen
```

`runDatagen` writes generated data and assets into `common/src/generated/resources`, which is on the
common main resource path. Generated output includes recipes, recipe advancements, block/item tags,
block loot tables, blockstates, item/block models, lang and EMI recipe metadata. Fabric
`fabric:load_conditions` (`all_mods_loaded`) are emitted for optional-mod recipes and loot tables.
Recipes use Fabric's fluid units (81 droplets = 1 mB), Create's `fluid_stack`/`fluid_tag` recipe
ingredients and `railways:paint_color` fluid components. The generator cache
(`common/src/generated/resources/.cache/`) is ignored by Git.

`scripts/translate_generated_recipes.py` is kept as a developer helper for converting legacy
upstream NeoForge recipe/loot JSON to the Fabric format used by this port; it is not needed for
normal datagen from this repository.

## Testing and verification

Development verification commands used for this port:

```bash
./gradlew :common:compileJava :fabric:compileJava
./gradlew :fabric:runDatagen
./gradlew :fabric:runServer     # stop after "Done (...)"
./gradlew :fabric:runClient     # stop after resource reload / title screen
./gradlew :fabric:build
```

The verified result of the port is:

- common and Fabric sources compile against Create Refabricated 6.0.0.0 and Fabric API 0.116.1;
- `runDatagen` completes and regenerates 2865 recipe files and 1445 loot-table files with Fabric
  conditions (285 recipe files and 285 block loot tables, 570 generated files total, carry
  `fabric:load_conditions`, and no `neoforge` references remain in generated resources);
- the dedicated dev server boots through registration and world load to `Done` without recipe,
  advancement or loot-table parsing errors;
- the dev client runs the mixin audit and resource reload without mixin application errors, and the
  rewritten client mixins (track overlays, monorail segment baking, carriage bogey visuals and train
  relocation) load cleanly;
- `:fabric:build` produces the remapped Fabric mod jar, and that production jar boots a clean Fabric
  dedicated server alongside Create Refabricated 6.0.0.0 and Fabric API 0.116.1 to `Done` with no
  Railway mixin application errors.

Railway does not currently have an automated GameTest suite; manual in-game verification of
gameplay, train visuals, optional mods and dedicated-server production jars is still recommended.
See [DIFFERENCES.md](DIFFERENCES.md) for known limitations.

## Differences from upstream

See [DIFFERENCES.md](DIFFERENCES.md) for the full list of platform, data, fluid, API and known
limitations compared with upstream Steam 'n' Rails 1.8.2 on NeoForge.

## Licensing + Credit

Create: Steam 'n' Rails Refabricated is an unofficial community port. Steam 'n' Rails is Copyright
The Railways Team and released under the GNU Lesser General Public License v3; this port is released
under the same LGPL-3.0-only license (see [LICENSE](LICENSE)).

| Component | License | Credit |
|---|---|---|
| Steam 'n' Rails (upstream) / this port | LGPL-3.0-only | The Railways Team / Layers of Railways |
| Create (upstream) | MIT | simibubi and contributors |
| Create Refabricated | MIT | The Refabricators |
| Fabric API / Fabric Loader | Apache-2.0 | FabricMC |
| Porting Lib, Ponder, Flywheel, Registrate, Forge Config API Port, Night Config | see bundled licenses | Fabricators of Create / CreateMod / Fuzs / contributors |
| MixinExtras | MIT | LlamaLad7 |
| Fabric ASM | Apache-2.0/LGPL-3.0 | Chocohead |

- [Create: Steam 'n' Rails](https://github.com/Layers-of-Railways/Railway) by The Railways Team —
  the original mod, content, textures, recipes and API.
- [Create Refabricated](https://github.com/The-Refabricators/Create) by The Refabricators — the
  Fabric dependency this port targets.
- [Create](https://github.com/Creators-of-Create/Create) by simibubi and contributors — the
  original train and kinetic systems this addon extends.

Upstream credits also apply: some code is from Create (MIT), Quilt Standard Libraries
(Apache-2.0), Security Craft (MIT), Neruina (MIT) and FramedBlocks (LGPL); see the upstream
repository for details.

Refabricated is an unofficial port and is not affiliated with or endorsed by the Steam 'n' Rails,
Create or NeoForge maintainers.
