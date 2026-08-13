package com.example.kingdomfall;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod("kingdomfall")
public class KingdomFall {
    public static final String MOD_ID = "kingdomfall";
    public static final Logger LOGGER = LogUtils.getLogger();

    public KingdomFall() {
        // FMLJavaModLoadingContext.get().getModEventBus() — УДАЛЕНО
        // Все события регистрируются через MinecraftForge.EVENT_BUS

        MinecraftForge.EVENT_BUS.register(new KingEventHandler());
        MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
        MinecraftForge.EVENT_BUS.register(new WorldGenHandler());

        LOGGER.info("KingdomFall Mod Loaded!");
    }
}