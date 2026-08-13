package com.example.kingdomfall;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ServerEventHandler {

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (KingDeathTracker.isKingDead(player.serverLevel())) {
            player.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            player.sendSystemMessage(Component.literal("§4§lКОРОЛЬ ПАЛ! Возрождение невозможно."));
        }
    }
}