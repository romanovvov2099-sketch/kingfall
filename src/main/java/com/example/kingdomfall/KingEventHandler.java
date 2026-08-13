package com.example.kingdomfall;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.TickTask;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;

public class KingEventHandler {

    private static final int KING_DEATH_DELAY_TICKS = 100; // 5 секунд при 20 TPS

    public static final String IS_KING_TAG = "IsKing";
    public static final String HAS_PANTS_TAG = "HasReceivedPants";
    public static final String KING_PANTS_NAME = "§6§lШтаны Короля";

    public static ItemStack createKingPants() {
        ItemStack pants = new ItemStack(Items.LEATHER_LEGGINGS);
        pants.setHoverName(Component.literal(KING_PANTS_NAME));
        return pants;
    }

    public static boolean isKingPants(ItemStack stack) {
        return stack.is(Items.LEATHER_LEGGINGS)
                && stack.hasCustomHoverName()
                && stack.getHoverName().getString().equals(KING_PANTS_NAME);
    }

    // Коронация при надевании, проверка статуса короля и взрыв при снятии
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!(event.player instanceof ServerPlayer player) || event.phase == TickEvent.Phase.END) return;

        CompoundTag tag = player.getPersistentData();
        boolean isKing = tag.getBoolean(IS_KING_TAG);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        boolean hasValidPants = isKingPants(legs);

        if (!isKing) {
            if (hasValidPants) {
                crownPlayer(player);
            }
            return;
        }

        // Если король без штанов или штаны не те — ВЗРЫВ
        if (!hasValidPants) {
            explodeKing(player);
        }
    }

    private void crownPlayer(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        tag.putBoolean(IS_KING_TAG, true);
        tag.putBoolean(HAS_PANTS_TAG, true);

        player.serverLevel().getServer().sendSystemMessage(
                Component.literal("§6§l" + player.getName().getString() + " стал Королём! Штаны нельзя снимать!")
        );
    }

    private void explodeKing(ServerPlayer player) {
        Level level = player.level();
        // Мощный взрыв, который убьёт короля (разрушения блоков false для безопасности спавна)
        level.explode(player, player.getX(), player.getY(), player.getZ(), 4.0f, 
                Level.ExplosionInteraction.NONE);
        
        player.kill();
        player.sendSystemMessage(Component.literal("§4§lВы попытались снять Штаны Короля!"));
    }

    // Смерть Короля → Хардкор + смерть всех
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        CompoundTag tag = player.getPersistentData();
        if (!tag.getBoolean(IS_KING_TAG)) return;

        ServerLevel level = player.serverLevel();
        MinecraftServer server = level.getServer();
        ServerLevel overworld = server.overworld();

        if (KingDeathTracker.isKingDead(overworld)) return;

        playKingDeathSound(server);
        server.sendSystemMessage(Component.literal("§4☠ Король мёртв..."));

        server.tell(new TickTask(server.getTickCount() + KING_DEATH_DELAY_TICKS, () ->
                finalizeKingDeath(server, level)
        ));
    }

    private void finalizeKingDeath(MinecraftServer server, ServerLevel deathLevel) {
        if (KingDeathTracker.isKingDead(server.overworld())) return;

        server.setDifficulty(Difficulty.HARD, true);

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.getPersistentData().getBoolean(IS_KING_TAG)) {
                p.setGameMode(GameType.SPECTATOR);
                p.setRespawnPosition(deathLevel.dimension(), null, 0, false, false);
                continue;
            }

            p.kill();
            p.setGameMode(GameType.SPECTATOR);
            p.setRespawnPosition(deathLevel.dimension(), null, 0, false, false);
            p.sendSystemMessage(Component.literal("§4§lКОРОЛЬ ПАЛ! Возрождение невозможно."));
        }

        KingDeathTracker.setKingDead(deathLevel, true);
        server.sendSystemMessage(Component.literal("§4☠ Король мёртв. Мир обречён."));
    }

    private void playKingDeathSound(MinecraftServer server) {
        // Откладываем на следующий тик: во время LivingDeathEvent пакет звука может не дойти до клиента
        server.execute(() -> {
            var sound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.KING_DEATH.get());
            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                onlinePlayer.connection.send(new ClientboundSoundPacket(
                        sound,
                        SoundSource.MUSIC,
                        onlinePlayer.getX(),
                        onlinePlayer.getY(),
                        onlinePlayer.getZ(),
                        1.0F,
                        1.0F,
                        server.overworld().getRandom().nextLong()
                ));
            }
            KingdomFall.LOGGER.info("King death sound sent to {} players", server.getPlayerList().getPlayerCount());
        });
    }

    // Восстановление данных при клонировании (смена измерения/смерть)
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        ServerPlayer original = (ServerPlayer) event.getOriginal();
        ServerPlayer newPlayer = (ServerPlayer) event.getEntity();

        boolean wasKing = original.getPersistentData().getBoolean(IS_KING_TAG);
        boolean hadPants = original.getPersistentData().getBoolean(HAS_PANTS_TAG);

        if (wasKing || hadPants) {
            newPlayer.getPersistentData().putBoolean(IS_KING_TAG, wasKing);
            newPlayer.getPersistentData().putBoolean(HAS_PANTS_TAG, hadPants);
        }
    }
}