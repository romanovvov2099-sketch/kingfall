package com.example.kingdomfall;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(KingdomFall.MOD_ID)
public class KingdomFall {
    public static final String MOD_ID = "kingdomfall";
    public static final Logger LOGGER = LogUtils.getLogger();

    public KingdomFall(IEventBus modEventBus) {
        ModSounds.SOUND_EVENTS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(new KingEventHandler());
        MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
        MinecraftForge.EVENT_BUS.register(new WorldGenHandler());

        LOGGER.info("KingdomFall Mod Loaded!");
    }
}