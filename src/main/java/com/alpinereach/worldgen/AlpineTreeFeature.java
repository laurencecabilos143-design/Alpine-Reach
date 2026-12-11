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
 * A small, deliberately irregular conifer. The feature builds a straight trunk,
 * several horizontal/rising branches, and overlapping leaf clusters so that
 * individual trees differ in height, crown width, and silhouette.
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

        if (!level.isEmptyBlock(origin) || !level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }

        int height = config.height().sample(random);
        int radius = config.canopyRadius().sample(random);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = 0; y < height; y++) {
            cursor.set(origin.getX(), origin.getY() + y, origin.getZ());
            if (!canReplace(level, cursor)) {
                return false;
            }
        }

        for (int y = 0; y < height; y++) {
            cursor.set(origin.getX(), origin.getY() + y, origin.getZ());
            setBlock(level, cursor, config.trunkProvider().getState(random, cursor));
        }

        BlockPos crown = new BlockPos(origin.getX(), origin.getY() + height - 1, origin.getZ());
        placeLeafBlob(level, random, config, crown, radius);
        placeLeafBlob(
                level,
                random,
                config,
                crown.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1),
                Math.max(1, radius - 1)
        );

        int branchCount = config.branches();
        for (int branch = 0; branch < branchCount; branch++) {
            int branchY = origin.getY() + Math.max(3, height - 2 - random.nextInt(Math.max(1, height / 3)));
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int branchLength = 2 + random.nextInt(3);
            BlockPos.MutableBlockPos branchPos = new BlockPos.MutableBlockPos(
                    origin.getX(), branchY, origin.getZ()
            );

            for (int step = 1; step <= branchLength; step++) {
                branchPos.move(direction);
                if (step % 2 == 0) {
                    branchPos.move(Direction.UP);
                }
                if (!canReplace(level, branchPos)) {
                    break;
                }
                setBlock(level, branchPos, config.trunkProvider().getState(random, branchPos));
            }

            placeLeafBlob(
                    level,
                    random,
                    config,
                    branchPos.above(),
                    Math.max(1, radius - 1)
            );
        }

        return true;
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir()
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.REPLACEABLE_BY_TREES);
    }

    private void placeLeafBlob(
            WorldGenLevel level,
            RandomSource random,
            AlpineTreeConfiguration config,
            BlockPos center,
            int radius
    ) {
        for (int dy = -1; dy <= 1; dy++) {
            int layerRadius = Math.max(1, radius - Math.abs(dy) / 2);
            int layerRadiusSquared = layerRadius * layerRadius + 1;
            for (int dx = -layerRadius; dx <= layerRadius; dx++) {
                for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                    if (dx * dx + dz * dz > layerRadiusSquared || random.nextFloat() < 0.16F) {
                        continue;
                    }
                    BlockPos leafPos = center.offset(dx, dy, dz);
                    if (canReplace(level, leafPos)) {
                        setBlock(level, leafPos, config.foliageProvider().getState(random, leafPos));
                    }
                }
            }
        }
    }
}
