package com.example.kingdomfall;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class KingDeathTracker extends SavedData {
    private static final String DATA_NAME = "kingdomfall_death_tracker";
    private boolean kingDead = false;

    public static KingDeathTracker get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            tag -> {
                KingDeathTracker tracker = new KingDeathTracker();
                if (tag != null) tracker.kingDead = tag.getBoolean("KingDead");
                return tracker;
            },
            KingDeathTracker::new,
            DATA_NAME
        );
    }

    public static void init(ServerLevel level) {
        get(level); // Форсирует создание/загрузку данных
    }

    public static boolean isKingDead(ServerLevel level) {
        return get(level).kingDead;
    }

    public static void setKingDead(ServerLevel level, boolean dead) {
        KingDeathTracker tracker = get(level);
        tracker.kingDead = dead;
        tracker.setDirty(); // Важно! Сохраняет изменения на диск
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("KingDead", kingDead);
        return tag;
    }
}