package com.alpinereach.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AlpineTreeConfiguration(
        BlockStateProvider trunkProvider,
        BlockStateProvider foliageProvider,
        IntProvider height,
        IntProvider canopyRadius,
        int branches,
        IntProvider trunkThickness,
        float branchStart,
        float droop,
        int canopyLayers,
        int tierSpacing,
        int minY,
        int maxY
) implements FeatureConfiguration {
    public static final Codec<AlpineTreeConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(AlpineTreeConfiguration::trunkProvider),
                    BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter(AlpineTreeConfiguration::foliageProvider),
                    IntProvider.CODEC.fieldOf("height").forGetter(AlpineTreeConfiguration::height),
                    IntProvider.CODEC.fieldOf("canopy_radius").forGetter(AlpineTreeConfiguration::canopyRadius),
                    Codec.intRange(0, 8).fieldOf("branches").forGetter(AlpineTreeConfiguration::branches),
                    IntProvider.CODEC.optionalFieldOf("trunk_thickness", ConstantInt.of(1))
                            .forGetter(AlpineTreeConfiguration::trunkThickness),
                    Codec.floatRange(0.0F, 1.0F).optionalFieldOf("branch_start", 0.35F)
                            .forGetter(AlpineTreeConfiguration::branchStart),
                    Codec.floatRange(-1.0F, 1.0F).optionalFieldOf("droop", 0.25F)
                            .forGetter(AlpineTreeConfiguration::droop),
                    Codec.intRange(1, 8).optionalFieldOf("canopy_layers", 3)
                            .forGetter(AlpineTreeConfiguration::canopyLayers),
                    Codec.intRange(1, 5).optionalFieldOf("tier_spacing", 2)
                            .forGetter(AlpineTreeConfiguration::tierSpacing),
                    Codec.intRange(-64, 320).optionalFieldOf("min_y", -64)
                            .forGetter(AlpineTreeConfiguration::minY),
                    Codec.intRange(-64, 320).optionalFieldOf("max_y", 320)
                            .forGetter(AlpineTreeConfiguration::maxY)
            ).apply(instance, AlpineTreeConfiguration::new));
}
