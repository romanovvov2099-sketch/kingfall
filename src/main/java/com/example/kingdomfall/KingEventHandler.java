package com.example.kingdomfall;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;      // ← ДОБАВЛЕНО
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;   // ← ДОБАВЛЕНО
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket; 
import net.minecraft.server.TickTask;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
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

    // Храним последнюю известную прочность штанов, чтобы детектировать изменение
    private static final String LAST_PANTS_DAMAGE_TAG = "LastPantsDamage";

    public static final String IS_KING_TAG = "IsKing";
    public static final String HAS_PANTS_TAG = "HasReceivedPants";
    public static final String KING_PANTS_NAME = "§6§lШтаны Короля";

    public static ItemStack createKingPants() {
        ItemStack pants = new ItemStack(ModItems.KING_PANTS.get());
        pants.setHoverName(Component.literal(KING_PANTS_NAME));
        return pants;
    }

    public static boolean isKingPants(ItemStack stack) {
        return stack.is(ModItems.KING_PANTS.get())
                && stack.hasCustomHoverName()
                && stack.getHoverName().getString().equals(KING_PANTS_NAME);
    }

    private void checkPantsDurability(ServerPlayer player, ItemStack pants) {
    int maxDamage = pants.getMaxDamage();
    int currentDamage = pants.getDamageValue();
    int remainingDurability = maxDamage - currentDamage;
    int maxDurabilityPercent = (int) ((double) remainingDurability / maxDamage * 100);
    
    // Проверяем, не было ли уже отправлено сообщение о низкой прочности
    CompoundTag tag = player.getPersistentData();
    boolean warned = tag.getBoolean("PantsDurabilityWarned");
    
    // Если прочность меньше 10% и предупреждение еще не отправлено
    if (maxDurabilityPercent < 10 && !warned) {
        // Отправляем сообщение игроку
        player.sendSystemMessage(
            Component.literal("§4§l⚠ ВНИМАНИЕ!  Штаны Короля почти сломались! Прочность: " + maxDurabilityPercent + "%")
        );
        
        // Отправляем сообщение всем игрокам
        player.serverLevel().getServer().sendSystemMessage(
            Component.literal("§6§l" + player.getName().getString() + " §4§l- Штаны Короля почти ПОРВАНЫ! (" + maxDurabilityPercent + "%)")
        );
        
        // Отмечаем, что предупреждение уже отправлено
        tag.putBoolean("PantsDurabilityWarned", true);
    }
    
    // Если прочность восстановилась выше 10% - сбрасываем флаг
    if (maxDurabilityPercent >= 10 && warned) {
        tag.putBoolean("PantsDurabilityWarned", false);
    }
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

        // --- ЛОГИКА ПОВРЕЖДЕНИЯ ШТАНОВ ---
        if (hasValidPants) {
            int currentDamage = legs.getDamageValue();
            int lastDamage = tag.getInt(LAST_PANTS_DAMAGE_TAG);

            // Если прочность изменилась (увеличилась damage value), значит был получен урон
            if (currentDamage > lastDamage) {
                playPantsDamageSound(player.serverLevel().getServer());
                tag.putInt(LAST_PANTS_DAMAGE_TAG, currentDamage); // Сохраняем новое значение
                
                // ✅ ПРОВЕРКА ПРОЧНОСТИ ШТАНОВ
                checkPantsDurability(player, legs);
            }
        } else {
            // Сбрасываем счетчик, если штаны сняты
            tag.putInt(LAST_PANTS_DAMAGE_TAG, 0);
        }
        // ---------------------------------

        // Если король без штанов или штаны не те — ВЗРЫВ
        if (!hasValidPants) {
            explodeKing(player);
        }
    }

    private void crownPlayer(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        tag.putBoolean(IS_KING_TAG, true);
        tag.putBoolean(HAS_PANTS_TAG, true);
        tag.putInt(LAST_PANTS_DAMAGE_TAG, 0); // Инициализируем счетчик урона

        player.serverLevel().getServer().sendSystemMessage(
                Component.literal("§6§l" + player.getName().getString() + " стал Королём! Штаны нельзя снимать!")
        );

        Level level = player.level();
        MinecraftServer server = level.getServer();
        String kingName = player.getName().getString(); 

        // 2. Заголовок на экране для ВСЕХ игроков
       // Отправка титула всем игрокам
        for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
            onlinePlayer.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            onlinePlayer.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("§6§lНОВЫЙ КОРОЛЬ!")
            ));
            onlinePlayer.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("§e" + kingName + " надел Штаны Короля") // ← ИСПРАВЛЕНО: используется kingName
            ));
        }


        playKingOnPantsSound(server);
    }

    private void explodeKing(ServerPlayer player) {
        Level level = player.level();
        MinecraftServer server = level.getServer();
        playKingDeathSound(server);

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
                        SoundSource.AMBIENT,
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

    private void playKingOnPantsSound(MinecraftServer server) {
        // Откладываем на следующий тик: во время LivingDeathEvent пакет звука может не дойти до клиента
        server.execute(() -> {
            var sound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.KING_PANTS_ON.get());
            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                onlinePlayer.connection.send(new ClientboundSoundPacket(
                        sound,
                        SoundSource.AMBIENT,
                        onlinePlayer.getX(),
                        onlinePlayer.getY(),
                        onlinePlayer.getZ(),
                        1.0F,
                        1.0F,
                        server.overworld().getRandom().nextLong()
                ));
            }
            KingdomFall.LOGGER.info("King pants on sound sent to {} players", server.getPlayerList().getPlayerCount());
        });
    }

    private void playPantsDamageSound(MinecraftServer server) {
        server.execute(() -> {
            var sound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.PANTS_DAMAGE.get());
            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
                // Звук играет рядом с королем, громкость чуть тише (0.8F)
                onlinePlayer.connection.send(new ClientboundSoundPacket(
                        sound,
                        SoundSource.PLAYERS, // Или BLOCKS, если хотите как звук блока
                        onlinePlayer.getX(),
                        onlinePlayer.getY(),
                        onlinePlayer.getZ(),
                        0.8F,
                        1.0F,
                        server.overworld().getRandom().nextLong()
                ));
            }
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