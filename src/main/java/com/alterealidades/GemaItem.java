package com.alterealidades;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class GemaItem extends Item {
    public GemaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (PowerData.has(sp)) {
                sp.displayClientMessage(Component.literal("Ya posees el poder de la gema.")
                        .withStyle(ChatFormatting.DARK_RED), true);
                return InteractionResultHolder.fail(stack);
            }
            PowerData.grant(sp);
            PowerData.setSel(sp, 0);
            sp.getAbilities().mayfly = true;
            sp.onUpdateAbilities();
            stack.shrink(1);

            ServerLevel sl = sp.serverLevel();
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.85f, 0.05f, 0.08f), 1.6f),
                    sp.getX(), sp.getY() + 1.0, sp.getZ(), 80, 0.6, 0.9, 0.6, 0.05);
            sl.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.5f);
            sp.displayClientMessage(Component.literal("Has absorbido la gema. [R] cambiar habilidad, [V] usar. Doble salto para volar.")
                    .withStyle(ChatFormatting.RED), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Click derecho para absorber su poder").withStyle(ChatFormatting.DARK_RED));
    }
}
