package com.example.kingdomfall;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WorldGenHandler {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ServerLevel overworld = player.getServer().overworld();
        WorldGenData data = overworld.getDataStorage()
                .computeIfAbsent(WorldGenData::load, WorldGenData::create, "kingdomfall_worldgen");

        if (data.isPantsGiven()) return;

        ItemStack pants = KingEventHandler.createKingPants();
        if (!player.getInventory().add(pants)) {
            player.drop(pants, false);
        }

        data.setPantsGiven(true);
        player.sendSystemMessage(Component.literal("§6§lВы получили Штаны Короля! Наденьте их, чтобы стать Королём."));
        KingdomFall.LOGGER.info("King pants given to first player: {}", player.getName().getString());
    }
}
