package com.example.kingdomfall;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class KingPantsItem extends ArmorItem {
    
    private static final ResourceLocation TEXTURE = 
            new ResourceLocation("kingdomfall", "textures/entity/armor/king_pantst_layer_2.png");

    public static final ArmorMaterial KING_PANTS_MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(Type type) {
            return 120;
        }

        @Override
        public int getDefenseForType(Type type) {
            return 2;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }

        @Override
        public String getName() {
            return KingdomFall.MOD_ID + ":king_pantst";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    public KingPantsItem() {
        super(KING_PANTS_MATERIAL, Type.LEGGINGS, new Item.Properties()
                .stacksTo(1)
                .durability(50)
        );
    }
}