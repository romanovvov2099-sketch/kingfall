package com.example.kingdomfall;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldGenData extends SavedData {
    private boolean pantsGiven = false;

    public static WorldGenData load(CompoundTag tag) {
        WorldGenData data = new WorldGenData();
        data.pantsGiven = tag.getBoolean("PantsGiven");
        return data;
    }

    public static WorldGenData create() {
        return new WorldGenData();
    }

    public boolean isPantsGiven() {
        return pantsGiven;
    }

    public void setPantsGiven(boolean value) {
        this.pantsGiven = value;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("PantsGiven", pantsGiven);
        return tag;
    }
}
