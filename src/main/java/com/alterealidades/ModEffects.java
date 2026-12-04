package com.alterealidades;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, AlteraMod.MODID);

    public static final RegistryObject<MobEffect> POWER = EFFECTS.register("poder_altera", PowerEffect::new);
    public static final RegistryObject<MobEffect> CUBED = EFFECTS.register("cubo", CubedEffect::new);

    private ModEffects() {}
}
