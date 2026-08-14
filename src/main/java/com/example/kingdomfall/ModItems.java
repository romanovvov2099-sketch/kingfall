package com.example.kingdomfall;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KingdomFall.MOD_ID);

    public static final RegistryObject<Item> KING_PANTS = ITEMS.register("king_pants", () -> new KingPantsItem());
}