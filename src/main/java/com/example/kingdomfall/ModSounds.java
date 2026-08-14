package com.example.kingdomfall;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, KingdomFall.MOD_ID);

    public static final RegistryObject<SoundEvent> KING_DEATH = register("king_death");
    public static final RegistryObject<SoundEvent> KING_PANTS_ON = register("king_pants_on");
    public static final RegistryObject<SoundEvent> PANTS_DAMAGE = register("pants_damage");

    private static RegistryObject<SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.tryBuild(KingdomFall.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
