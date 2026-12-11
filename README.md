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
- A custom overworld noise-settings resource with:
  - amplified-style mountain density shaping,
  - custom surface rules for grass, dirt, coarse dirt, gravel, stone, and high-altitude
    snow,
  - custom spawn-target and sea-level configuration.
- A server smoke test that generated a world from `level-type=alpine_reach:alpine_reach`
  and confirmed all five custom biomes and custom spruce logs/leaves in the saved region
  files.

## What is not implemented yet

This is the first playable foundation, not a finished world-generation overhaul.

- Terrain shaping currently reuses the vanilla amplified density router inside a custom
  noise-settings resource. A fully authored mountain/valley/river density router is the
  next milestone.
- Rivers are represented by the `river_valley` biome band but are not yet carved by a
  dedicated river noise or carver.
- Biome distribution is currently a simple continentalness-band approximation. It will be
  replaced with a richer multi-noise climate table.
- No client UI screenshot test has been run in this headless environment. The world preset
  tag and language key are present; the preset is exercised through the dedicated-server
  `level-type` path.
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

## Design notes

- The world preset is data-driven so the create-world screen can discover it through
  `minecraft:normal` world-preset tags.
- Biome selection uses `minecraft:multi_noise` with explicit climate parameter entries,
  which keeps the biome table inspectable and easy to replace with a generated table later.
- The tree feature deliberately avoids a single repeated silhouette: height, crown radius,
  branch count, branch direction, and leaf gaps are randomized per tree.
- Surface rules are authored as data rather than hard-coded Java so terrain artists can
  iterate without recompiling.
