package com.alterealidades;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.joml.Vector3f;

public final class AbilityManager {
    public static final String[] NAMES = {
            "Desmoronar", "Castillo de Doom", "Alterar bioma", "Dimension propia",
            "Levitacion", "Cielo carmesi", "Entrar en la mente"
    };

    private static final DustParticleOptions RED_DUST =
            new DustParticleOptions(new Vector3f(0.85f, 0.05f, 0.08f), 1.4f);

    private AbilityManager() {}

    public static void cycle(ServerPlayer p) {
        int s = (PowerData.getSel(p) + 1) % NAMES.length;
        PowerData.setSel(p, s);
        p.displayClientMessage(Component.literal("Habilidad " + (s + 1) + ": " + NAMES[s])
                .withStyle(ChatFormatting.RED), true);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.5f, 0.6f);
    }

    public static void use(ServerPlayer p) {
        if (p.hasEffect(ModEffects.CUBED.get())) return;
        long now = p.level().getGameTime();
        if (now < PowerData.getCd(p)) return;

        int s = PowerData.getSel(p);
        switch (s) {
            case 0 -> desmoronar(p, now);
            default -> p.displayClientMessage(Component.literal("Habilidad " + (s + 1) + " (" + NAMES[s]
                    + "): llegara en una fase posterior").withStyle(ChatFormatting.GRAY), true);
        }
    }

    /** Habilidad 1. */
    private static void desmoronar(ServerPlayer p, long now) {
        ServerLevel level = p.serverLevel();
        PowerData.setCd(p, now + 40);

        // Agachado: invisible 5 segundos.
        if (p.isShiftKeyDown()) {
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, false, true));
            level.sendParticles(RED_DUST, p.getX(), p.getY() + 1.0, p.getZ(), 60, 0.5, 0.9, 0.5, 0.05);
            level.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.5f);
            return;
        }

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(10.0),
                e -> e != p && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand)
                        && e.distanceToSqr(p) <= 100.0 && !e.hasEffect(ModEffects.CUBED.get()));

        for (LivingEntity e : targets) {
            e.addEffect(new MobEffectInstance(ModEffects.CUBED.get(), CubedEffect.DURATION, 0, false, false, false));
            level.sendParticles(RED_DUST, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 25,
                    e.getBbWidth() / 2, e.getBbHeight() / 2, e.getBbWidth() / 2, 0.02);
        }

        // Ondas rojas que se expanden desde el jugador.
        for (int ring = 0; ring < 3; ring++) {
            double r = 3.5 * (ring + 1);
            int n = 48 + ring * 24;
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                level.sendParticles(RED_DUST, p.getX() + Math.cos(a) * r, p.getY() + 0.15 + ring * 0.1,
                        p.getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0.0);
            }
        }
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, p.getX(), p.getY() + 1.0, p.getZ(), 60, 4.0, 1.0, 4.0, 0.02);
        level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2f, 0.6f);
    }
}
