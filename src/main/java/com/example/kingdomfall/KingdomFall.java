package com.example.kingdomfall;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(KingdomFall.MOD_ID)
public class KingdomFall {
    public static final String MOD_ID = "kingdomfall";
    public static final Logger LOGGER = LogUtils.getLogger();

    @SuppressWarnings("removal")
    public KingdomFall() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);

        // Регистрируем серверные события
        MinecraftForge.EVENT_BUS.register(new KingEventHandler());
        MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
        MinecraftForge.EVENT_BUS.register(new WorldGenHandler());

        LOGGER.info("KingdomFall Mod Loaded!");
    }
}