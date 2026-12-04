package com.alterealidades;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

/** Efecto invisible y permanente: sirve para que todos los clientes sepan quién tiene el poder (alas). */
public class PowerEffect extends MobEffect {
    public PowerEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xAA0000);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>(); // la leche no lo quita
    }
}
