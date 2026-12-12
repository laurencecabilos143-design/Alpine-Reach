package com.alpinereach.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Irregular alpine conifer with a layered crown and connected branch whorls.
 * Shape is intentionally asymmetric: tiers vary in branch count, length and
 * height, and canopy disks are offset and perforated so no two trees match.
 */
public class AlpineTreeFeature extends Feature<AlpineTreeConfiguration> {
    public AlpineTreeFeature(Codec<AlpineTreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<AlpineTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        AlpineTreeConfiguration config = context.config();

        if (!canReplace(level, origin) || !level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        if (origin.getY() < config.minY() || origin.getY() > config.maxY()) {
            return false;
        }

        int thickness = Math.max(1, Math.min(2, config.trunkThickness().sample(random)));
        if (thickness == 2) {
            for (int dx = 0; dx < 2 && thickness == 2; dx++) {
                for (int dz = 0; dz < 2; dz++) {
                    BlockPos p = origin.offset(dx, 0, dz);
                    if (!canReplace(level, p) || !level.getBlockState(p.below()).is(BlockTags.DIRT)) {
                        thickness = 1;
                        break;
                    }
                }
            }
        }

        int desiredHeight = config.height().sample(random);
        int height = desiredHeight;
        outer:
        for (int y = 0; y < desiredHeight; y++) {
            for (int dx = 0; dx < thickness; dx++) {
                for (int dz = 0; dz < thickness; dz++) {
                    if (!canReplace(level, origin.offset(dx, y, dz))) {
                        height = y;
                        break outer;
                    }
                }
            }
        }
        if (height < 5) {
            return false;
        }

        int radius = Math.max(1, config.canopyRadius().sample(random));
        int centerX = origin.getX() + (thickness - 1) / 2;
        int centerZ = origin.getZ() + (thickness - 1) / 2;
        int topY = origin.getY() + height - 1;
        int startY = origin.getY() + Math.max(2, (int) Math.floor(height * config.branchStart()));

        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx < thickness; dx++) {
                for (int dz = 0; dz < thickness; dz++) {
                    BlockPos p = origin.offset(dx, y, dz);
                    setBlock(level, p, config.trunkProvider().getState(random, p));
                }
            }
        }

        int layers = Math.max(1, config.canopyLayers());
        int spacing = Math.max(1, config.tierSpacing());
        for (int layer = 0; layer < layers; layer++) {
            int y = topY - layer * spacing;
            if (y < startY - 1) {
                break;
            }
            float t = layers == 1 ? 0.0F : (float) layer / (layers - 1);
            int layerRadius = Math.max(1, Math.round(radius * (1.0F - 0.5F * t)));
            placeCanopyLayer(level, random, config, centerX, y, centerZ, layerRadius, t);
        }
        for (int i = 0; i < 3; i++) {
            placeLeafDisk(level, random, config, centerX, topY + i, centerZ, Math.max(0, 1 - i), 0.0F);
        }

        int tiers = Math.max(1, (topY - startY) / spacing);
        int budget = Math.max(1, config.branches());
        for (int tier = 0; tier < tiers; tier++) {
            int y = startY + tier * spacing;
            if (y >= topY) {
                break;
            }
            float tierT = tiers == 1 ? 0.0F : (float) tier / (tiers - 1);
            int baseLength = Math.max(2, Math.round(radius * (1.0F - 0.35F * tierT)));
            int count = Math.min(4, Math.max(1, budget / Math.max(1, tiers)) + (random.nextBoolean() ? 1 : 0));
            double startAngle = random.nextDouble() * Math.PI * 2.0;
            for (int b = 0; b < count; b++) {
                double angle = startAngle + (Math.PI * 2.0 * b / count) + (random.nextDouble() - 0.5) * 0.7;
                int dx = (int) Math.round(Math.cos(angle));
                int dz = (int) Math.round(Math.sin(angle));
                if (dx == 0 && dz == 0) {
                    dx = 1;
                }
                placeBranch(level, random, config, centerX, y, centerZ, dx, dz, baseLength + random.nextInt(2));
            }
        }
        return true;
    }

    private void placeBranch(
            WorldGenLevel level,
            RandomSource random,
            AlpineTreeConfiguration config,
            int x,
            int y,
            int z,
            int dx,
            int dz,
            int length
    ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
        boolean diagonal = dx != 0 && dz != 0;
        boolean xTurn = true;
        float droop = config.droop();

        for (int step = 0; step < length; step++) {
            if (diagonal) {
                if (xTurn) {
                    pos.move(dx, 0, 0);
                } else {
                    pos.move(0, 0, dz);
                }
                xTurn = !xTurn;
            } else {
                pos.move(dx, 0, dz);
            }

            if (step > 0 && step % 3 == 0) {
                if (random.nextFloat() < Math.abs(droop)) {
                    pos.move(droop > 0.0F ? Direction.DOWN : Direction.UP);
                } else if (random.nextFloat() < 0.25F) {
                    pos.move(Direction.UP);
                }
            }

            if (!canReplace(level, pos)) {
                break;
            }
            setBlock(level, pos, config.trunkProvider().getState(random, pos));
            if (step % 2 == 0 || step == length - 1) {
                placeLeafCluster(level, random, config, pos.above(), 1 + random.nextInt(2), 0.12F);
            }
        }
        placeLeafCluster(level, random, config, pos.above(), 1 + random.nextInt(2), 0.05F);
    }

    private void placeCanopyLayer(
            WorldGenLevel level,
            RandomSource random,
            AlpineTreeConfiguration config,
            int cx,
            int y,
            int cz,
            int radius,
            float t
    ) {
        int ox = random.nextInt(3) - 1;
        int oz = random.nextInt(3) - 1;
        placeLeafDisk(level, random, config, cx + ox, y, cz + oz, radius, 0.10F + 0.10F * t);
        if (radius > 1) {
            placeLeafDisk(level, random, config, cx, y + 1, cz, radius - 1, 0.18F + 0.10F * t);
        }
    }

    private void placeLeafDisk(
            WorldGenLevel level,
            RandomSource random,
            AlpineTreeConfiguration config,
            int cx,
            int y,
            int cz,
            int radius,
            float holeChance
    ) {
        int r2 = radius * radius + 1;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > r2 || random.nextFloat() < holeChance) {
                    continue;
                }
                BlockPos p = new BlockPos(cx + dx, y, cz + dz);
                if (canReplace(level, p)) {
                    setBlock(level, p, config.foliageProvider().getState(random, p));
                }
            }
        }
    }

    private void placeLeafCluster(
            WorldGenLevel level,
            RandomSource random,
            AlpineTreeConfiguration config,
            BlockPos center,
            int radius,
            float holeChance
    ) {
        for (int dy = -1; dy <= 1; dy++) {
            int layerRadius = Math.max(1, radius - Math.abs(dy) / 2);
            int l2 = layerRadius * layerRadius + 1;
            for (int dx = -layerRadius; dx <= layerRadius; dx++) {
                for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                    if (dx * dx + dz * dz > l2 || random.nextFloat() < holeChance) {
                        continue;
                    }
                    BlockPos p = center.offset(dx, dy, dz);
                    if (canReplace(level, p)) {
                        setBlock(level, p, config.foliageProvider().getState(random, p));
                    }
                }
            }
        }
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.REPLACEABLE_BY_TREES);
    }
}
