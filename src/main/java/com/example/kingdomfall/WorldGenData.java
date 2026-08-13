package com.example.kingdomfall;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldGenData extends SavedData {
    private boolean chestGenerated = false;

    public static WorldGenData load(CompoundTag tag) {
        WorldGenData data = new WorldGenData();
        data.chestGenerated = tag.getBoolean("ChestGenerated");
        return data;
    }

    public static WorldGenData create() {
        return new WorldGenData();
    }

    public boolean isChestGenerated() {
        return chestGenerated;
    }

    public void setChestGenerated(boolean value) {
        this.chestGenerated = value;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("ChestGenerated", chestGenerated);
        return tag;
    }
}