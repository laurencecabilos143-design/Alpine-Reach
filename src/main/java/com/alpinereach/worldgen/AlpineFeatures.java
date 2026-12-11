package com.alpinereach.worldgen;

import com.alpinereach.AlpineReach;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class AlpineFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, AlpineReach.MOD_ID);

    public static final RegistryObject<AlpineTreeFeature> ALPINE_TREE =
            FEATURES.register("alpine_tree", () -> new AlpineTreeFeature(AlpineTreeConfiguration.CODEC));

    private AlpineFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
