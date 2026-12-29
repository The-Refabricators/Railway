# Differences from upstream Create: Steam 'n' Rails 1.8.2

This document records how Create: Steam 'n' Rails Refabricated differs from upstream Steam 'n'
Rails 1.8.2 for NeoForge 1.21.1 / Create 6.0.10. It is an unofficial Fabric port; fresh Fabric
worlds and datapacks are the supported use case.

## Platform and packaging

- **Loader and API:** NeoForge is replaced by Fabric Loader 0.16.10+ and Fabric API 0.116.1+ on
  Minecraft 1.21.1 and Java 21. The shared Architectury `common` module and the `fabric` module are
  built; the inactive upstream NeoForge module and its build configuration were removed from the
  repository.
- **Target dependency:** This port targets **Create Refabricated** (`com.simibubi.create`, mod id
  `create`, version `6.0.0.0+mc1.21.1`, based on upstream Create 6.0.10 with Flywheel 1.0.6 and
  Ponder 1.0.69). Porting Lib modules, Ponder, Flywheel, Registrate and Forge Config API Port are
  supplied by Create Refabricated at runtime.
- **Mod metadata:** `fabric.mod.json` replaces `META-INF/neoforge.mods.toml`. The mod uses a
  four-part version (`1.8.2.0+fabric-mc1.21.1`), where the trailing `.0` is reserved for Fabric
  port revisions. The mod id remains `railways`; block, item, fluid, entity, recipe, advancement
  and config ids are unchanged. MixinExtras and Fabric ASM are embedded in the jar; Porting Lib,
  Ponder, Flywheel and the other Create Refabricated libraries are not duplicated in this jar.
- **Build dependency resolution:** Gradle resolves Create Refabricated from `-PcreateJar=...` /
  `CREATE_JAR`, a sibling `../create-refabricated/build/libs/create-fabric-1.21.1-6.0.0.0+mc1.21.1.jar`
  checkout, or Maven Local / GitHub Packages (`https://maven.pkg.github.com/The-Refabricators/Create`).
  GitHub Actions (`.github/workflows/build.yml` and `.github/workflows/release.yml`) check out and
  build `The-Refabricators/Create` (`port/fabric/1.21.1`, cached by commit SHA), build Railway
  against it, and run `./scripts/run_server_smoke.sh`.
- **Mappings and build:** Official Mojang mappings with Parchment `2024.11.17`, Loom/Architectury
  injection and access-widener injection. The build output is written under `fabric/build/libs/`
  (for example `Steam_Rails-1.8.2.0+fabric-mc1.21.1-local.jar` locally).
- **Publishing:** Upstream Maven, Modrinth and CurseForge publishing configuration was removed for
  the fork. GitHub releases are published from `.github/workflows/release.yml` using the tag
  convention `v1.21.1-<mod version>` (for example `v1.21.1-1.8.2.0`) and attach the Fabric jar built
  with `RELEASE_BUILD=true`; `.github/modrinth/fields.md` remains the template for a future Modrinth
  page.

## Create Refabricated API adaptations

- **Create 6.0.10 API alignment:** Create Refabricated `6.0.0.0+mc1.21.1` incorporates upstream
  Create 6.0.10 (Flywheel 1.0.6, Ponder 1.0.69), so upstream Steam 'n' Rails 1.8.2's 6.0.10 API
  usage is preserved directly — including `ITrackBlock.prepareTrackOverlay(Affine<Self>, ...)`,
  `BezierConnection.SegmentAngles`, `TrackVisual`, `CarriageContraptionVisual`, `SignalVisual` /
  `TrackObserverVisual` phantom overlay refresh mixins, `SpecialModels`, `TrainRelocator` /
  `TrainRelocationPacket` / `CarriageContraptionEntity` interaction checks, `ClientContraption`
  block-entity lookup, and Create's `com.simibubi.create.api.data.recipe.*` providers.
- **Packets:** Create Refabricated uses Catnip's payload registry for custom packets. The old
  multiloader `PacketSetImpl`/`PlayerSelectionImpl` and the old `CreateCodecsMixin`/`FluidHelperMixin`
  are gone. Railway's packets register through `CatnipPacketRegistry`; `TrainRelocationPacketMixin`
  and `TrainRelocator` mixins target the Create 6.0.10 packet record and
  `ServerboundPacketPayload.handle(ServerPlayer)` API.
- **Fluids and components:** Create Refabricated stores fluid data in Fabric `FluidVariant`/component
  form and provides `com.simibubi.create.infrastructure.fabric.transfer.fluid.FluidStack` with a
  component-aware codec. Paint color is stored in the `railways:paint_color` data component, and
  fuel tank/mounted storage uses Fabric's transfer storage views. The removed `FluidHelperMixin`
  targeted a `FluidHelper.deserializeFluidStack` method that no longer exists; the removed
  `CreateCodecsMixin` worked around an older Create Fabric fluid-NBT bug that the component-aware
  codec no longer has.
- **Removed obsolete mixins/classes:** The following upstream classes were removed or replaced for
  the Fabric port:
  - `CreateCodecsMixin`, `FluidHelperMixin`: replaced by Create Refabricated's component-aware fluid
    codec and Catnip/component fluid handling.
  - `MixinLootDataManager`: `net.minecraft.world.level.storage.loot.LootDataManager` is not present
    in Minecraft 1.21.1; optional-mod compatibility loot is instead excluded with
    `fabric:all_mods_loaded`.
  - `BoilerBlockMixin`: Create Refabricated no longer has `ReducedDestroyEffects`; boiler blocks no
    longer get the reduced destroy-particle effect (cosmetic).
  - `PacketSetImpl`, `PlayerSelectionImpl`, `MultiloaderFluidStackImpl`: replaced by Create
    Refabricated's Catnip networking and Fabric/Create fluid types.
  - `RailwaysMechanicalCraftingRecipeGenImpl` and `BoilerBlockPlacementHelperImpl`: consolidated or
    removed where Create Refabricated provides the corresponding hook/API directly.
- **Advancement triggers:** Custom Railway advancement triggers are registered from the Fabric init
  path via `ModSetupLate.registerAdvancements()` so generated `railways:*_builtin` advancement
  criteria resolve.

## Data generation and data conditions

- **Fabric datagen:** `RailwaysDataFabric` (registered under `fabric-datagen`) drives Fabric's data
  generation API. `./gradlew :fabric:runDatagen` writes into `common/src/generated/resources`; the
  generator cache under `.cache/` is ignored by Git and not committed.
- **Conditions:** Every upstream `neoforge:conditions` gate on optional-mod content is emitted as a
  Fabric `fabric:load_conditions` resource condition (`fabric:all_mods_loaded`). In the generated
  resources, 285 recipe files and 285 block loot-table files carry conditions (570 files total).
  Optional track recipes use Fabric-format ingredients/results and only load when the matching mod
  is installed. Optional compat-track block loot tables are emitted by `CompatTrackLootProvider`
  (with a Registrate loot-provider mixin skipping the default unconditional drop) so they carry the
  same mod-loaded condition and do not fail on missing items.
- **Recipe format:** Generated processing recipes use `fluid_stack` and `fluid_tag` ingredients with
  component maps, and Create 6.0.0.0/Fabric result objects (`{"item": {...}}`, `{"fluid": ...}`).
  `transitional_item` and nested `sequence` steps use the same Fabric format. Railway's recipe
  generators extend Create's generic Fabric recipe-provider bases instead of Create's concrete
  recipe generators, so only `railways:` recipes are emitted (no duplicate Create recipes under the
  Railway namespace).
- **Fluid units:** Fabric transfer uses droplets (81 droplets = 1 mB). Generated fluid amounts are in
  droplets (for example 125 mB becomes 10125 droplets), matching Create Refabricated's generated
  recipes. Code that manipulates amounts uses `FluidUnits.bucket()` (81000 droplets) and
  `PaintPitcherItem.FLUID_PER_LEVEL` (bucket/8).
- **OBJ models:** Hand-maintained and regenerated OBJ model JSON files use the Porting Lib loader
  key (`porting_lib:loader: porting_lib:obj`) with `loader: forge:obj`; the upstream
  `neoforge:obj` loader id was normalized. OBJ model geometry remains the same.
- **Legacy converter:** `scripts/translate_generated_recipes.py` remains available to convert
  legacy upstream NeoForge recipe/loot JSON (conditions, fluid stacks, results) to the Fabric format
  if an upstream resource tree needs to be merged again.

## Behaviour, integrations and verification notes

- **Optional track compatibility:** Biomes O' Plenty, Oh The Biomes You'll Go, Blue Skies, Twilight
  Forest, TerraFirmaCraft, Nature's Spirit, Create: Dreams and Desires, Quark and Hex Casting track
  data is generated and gated by Fabric conditions. These mods are not part of the dev run by
  default; their generated recipes/loot have been load-validated, but full in-game testing with each
  optional mod is not automated.
- **Recipe viewers:** The EMI plugin (`com.railwayteam.railways.compat.emi.fabric.RailwaysEmiPlugin`)
  is ported to the Fabric EMI entrypoint and generates EMI excluded tags/default recipe metadata.
  JEI is added to the dev runtime (`modLocalRuntime`) so EMI's Jemi classes load during mixin audit
  in development; Railway does not register a separate JEI plugin. Recipe viewer support for
  Railway's Create-based recipes otherwise goes through Create Refabricated.
- **Voice Chat and Sable:** Voice Chat and Sable are compile-only optional integrations; their
  mixins are conditionally enabled through the mixin plugin when the corresponding mods are present.
  They are not bundled.
- **Commands and configs:** Commands are registered through Fabric's command registration API.
  Forge Config API Port v4 (`NeoForgeConfigRegistry`/`NeoForgeModConfigEvents`) backs the same
  `railways-client.toml`, `railways-common.toml` and `railways-server.toml` files and keys as
  upstream.
- **World data:** Fresh Fabric worlds/datapacks are the supported use case. NeoForge worlds are not
  migrated; upstream datafixer code is retained where it compiles, but cross-loader world conversion
  is not a goal of this port.
- **Dev runtime:** The dev runtime includes EMI, JEI and Mod Menu. Additional optional-mod runtime
  switches from upstream's Fabric build file (BYG, Hex Casting, Sodium, Tweakeroo, etc.) were not
  carried over because those artifacts target older Minecraft/mod versions; add them manually if
  testing optional compatibility.
- **Repository cleanup:** The inactive `neoforge/` module, IDE metadata (`.idea/`), upstream design
  scratch assets (`development_assets/`), Crowdin configuration/localization workflow and dead
  NeoForge/publishing Gradle configuration were removed. The repository is Fabric-only and mirrors
  the Refabricated port branch/release conventions (`port/fabric/1.21.1` default branch, GitHub
  release workflow and release body).
- **Production remapping:** Mixins on Create classes keep `remap = false` for mod method names and
  mark vanilla-targeting injections with `remap = true` so Loom generates the required production
  refmap entries. This was verified by booting the remapped production jar with Create Refabricated
  6.0.0.0 and Fabric API 0.116.1 on a clean dedicated server.
- **Tests:** The port has been verified by compilation, `runDatagen`, a dedicated dev server boot to
  `Done` with clean recipe/advancement/loot loading, a dev client startup through mixin audit and
  resource reload, remapped jar packaging, and a clean production-jar dedicated server boot alongside
  Create Refabricated. There is no automated GameTest suite for Railway yet; in-game gameplay,
  visuals and each optional mod combination should still be smoke-tested manually before a public
  release.
