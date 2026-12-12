# Alpine Reach

Alpine Reach is a standalone Minecraft **Forge 1.20.1** world-generation mod. It adds a
selectable world type with custom alpine biomes, a custom conifer tree feature, and a
mountain-oriented terrain configuration.

This repository is the mod project itself. It does not depend on any earlier Alpine Reach
source archive.

## Target

- Minecraft: **1.20.1**
- Loader: **Forge 47.4.29**
- Java: **17**
- Mod id: `alpine_reach`
- World type id: `alpine_reach:alpine_reach`

## What is implemented

- A selectable **Alpine Reach** world preset, registered through the vanilla world-preset
  tag used by the create-world screen.
- Five custom biomes:
  - Alpine Forest
  - Mountain Forest
  - Rocky Highlands
  - Alpine Meadow
  - River Valley
- A custom `alpine_tree` feature with:
  - variable trunk height,
  - horizontal and rising branches,
  - overlapping irregular leaf clusters,
  - configurable trunk/foliage state providers.
- Two configured tree species (`alpine_spruce`, `alpine_pine`) and seven placed-tree
  variants for sparse, meadow, river, common, tall, and dense forest placement.
- A custom overworld noise-settings resource with an authored density router:
  - a continentalness x erosion offset spline for mountain massing,
  - folded-ridge shaping plus low-frequency range and mid-frequency terrain detail noise,
  - continent-dependent factor and jaggedness for steep alpine slopes,
  - a custom river-carve density function driven by a warped 2D river-path noise,
  - custom surface rules for grass, dirt, coarse dirt, gravel, stone on steep/high
    ground, and high-altitude snow.
- A server smoke test that generated a world from `level-type=alpine_reach:alpine_reach`
  and confirmed all five custom biomes, custom spruce/pine trees, varied terrain heights,
  steep slopes, and water blocks in the saved region files.

## What is not implemented yet

This is the second playable foundation, not a finished world-generation overhaul.

- River carving is data-driven and follows a noise path. Water is only present where the
  carved riverbed falls below sea level (y=63); high-altitude river sections are dry
  channels. Waterfalls and elevated river water are not implemented yet.
- River width and depth are tuned for the current seed set but still need broader
  seed-by-seed balancing and visual review in a Minecraft client.
- Biome distribution is currently a continentalness-band approximation. It will be
  replaced with a richer multi-noise climate table.
- No client UI screenshot test has been run in this headless environment. Validation used
  dedicated-server generation, NBT/heightmap analysis, and `/locate biome`; no client
  screenshots are claimed.
- No structures, vegetation models, or datapack-driven config options are included yet.

## Project layout

```
src/main/java/com/alpinereach/
  AlpineReach.java                  mod entry point
  worldgen/
    AlpineFeatures.java             feature DeferredRegister
    AlpineTreeConfiguration.java    custom tree codec
    AlpineTreeFeature.java          custom tree placement logic

src/main/resources/
  META-INF/mods.toml
  pack.mcmeta
  assets/alpine_reach/lang/en_us.json
  data/alpine_reach/worldgen/
    biome/                          five custom biomes
    configured_feature/             alpine_spruce, alpine_pine
    placed_feature/                 tree placement variants
    density_function/terrain/       offset, factor, jaggedness, depth, river carve
    noise/                          range, ridge, terrain detail, river path/width/warp
    noise_settings/alpine_reach.json
    world_preset/alpine_reach.json
  data/minecraft/tags/worldgen/world_preset/normal.json
```

## Build

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew build
```

The production jar is written to `build/libs/alpine_reach-0.1.0.jar`.

## Test a world

A dedicated server can be started with the custom preset directly:

```properties
# run/server.properties
level-type=alpine_reach:alpine_reach
level-name=alpine_test
```

```bash
./gradlew runServer
```

Useful in-game checks:

```mcfunction
/locate biome alpine_reach:alpine_forest
/locate biome alpine_reach:mountain_forest
/locate biome alpine_reach:rocky_highlands
/locate biome alpine_reach:alpine_meadow
/locate biome alpine_reach:river_valley
```

## Milestone 2 terrain validation

The current density router was exercised on a dedicated server with seed
`alpine-reach-m2-001` (level `alpine_m2_seed1p`):

- `/locate biome` found all five biomes within the generated area.
- Parsed `Heightmaps.WORLD_SURFACE` from the saved region files showed a height range of
  roughly 92 to 276 blocks, with steep-slope samples and high-altitude stone/snow surfaces.
- Parsed block-state palettes confirmed grass, dirt, coarse dirt, gravel, stone, snow,
  spruce logs, spruce leaves, and water blocks in the generated chunks.
- A rendered heightmap from the same data was used to inspect mountain, valley, cliff, and
  river-corridor placement. This is server-side analysis only; no Minecraft client
  screenshots were captured in this headless environment.

## Design notes

- The world preset is data-driven so the create-world screen can discover it through
  `minecraft:normal` world-preset tags.
- Biome selection uses `minecraft:multi_noise` with explicit climate parameter entries,
  which keeps the biome table inspectable and easy to replace with a generated table later.
- The tree feature deliberately avoids a single repeated silhouette: height, crown radius,
  branch count, branch direction, and leaf gaps are randomized per tree.
- Surface rules are authored as data rather than hard-coded Java so terrain artists can
  iterate without recompiling.
