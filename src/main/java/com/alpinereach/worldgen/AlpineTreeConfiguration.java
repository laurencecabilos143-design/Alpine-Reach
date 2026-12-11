package com.alpinereach.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AlpineTreeConfiguration(
        BlockStateProvider trunkProvider,
        BlockStateProvider foliageProvider,
        IntProvider height,
        IntProvider canopyRadius,
        int branches
) implements FeatureConfiguration {
    public static final Codec<AlpineTreeConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(AlpineTreeConfiguration::trunkProvider),
                    BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter(AlpineTreeConfiguration::foliageProvider),
                    IntProvider.CODEC.fieldOf("height").forGetter(AlpineTreeConfiguration::height),
                    IntProvider.CODEC.fieldOf("canopy_radius").forGetter(AlpineTreeConfiguration::canopyRadius),
                    Codec.intRange(0, 6).fieldOf("branches").forGetter(AlpineTreeConfiguration::branches)
            ).apply(instance, AlpineTreeConfiguration::new));
}
