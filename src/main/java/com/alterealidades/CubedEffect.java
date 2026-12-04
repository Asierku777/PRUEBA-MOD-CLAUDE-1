package com.alterealidades;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/** Estado "desmoronado" de la habilidad 1. Dura 7 segundos. */
public class CubedEffect extends MobEffect {
    public static final int DURATION = 140; // 7 s

    public CubedEffect() {
        super(MobEffectCategory.HARMFUL, 0xAA0000);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "7f5a2c1e-3b4d-4e6f-8a9b-1c2d3e4f5a6b",
                -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>();
    }
}
