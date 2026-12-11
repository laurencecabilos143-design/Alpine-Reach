package com.alpinereach;

import com.alpinereach.worldgen.AlpineFeatures;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(AlpineReach.MOD_ID)
public final class AlpineReach {
    public static final String MOD_ID = "alpine_reach";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AlpineReach(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        AlpineFeatures.register(modEventBus);
        LOGGER.info("Alpine Reach world generation loaded");
    }
}
