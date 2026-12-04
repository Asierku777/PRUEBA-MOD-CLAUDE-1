package com.alterealidades;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.phys.Vec3;

@Mod.EventBusSubscriber(modid = AlteraMod.MODID)
public final class CommonEvents {
    private CommonEvents() {}

    /** Mantiene el efecto-marca y el vuelo pasivo en los jugadores con poder. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        Player p = e.player;
        if (!PowerData.has(p)) return;
        if (!p.hasEffect(ModEffects.POWER.get())) {
            p.addEffect(new MobEffectInstance(ModEffects.POWER.get(), MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        }
        if (!p.getAbilities().mayfly && !p.isSpectator()) {
            p.getAbilities().mayfly = true;
            p.onUpdateAbilities();
        }
    }

    /** Los desmoronados no se pueden mover (solo caer). */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent e) {
        LivingEntity ent = e.getEntity();
        if (!ent.hasEffect(ModEffects.CUBED.get())) return;
        Vec3 m = ent.getDeltaMovement();
        ent.setDeltaMovement(0, Math.min(m.y, 0), 0);
        if (ent instanceof Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent e) {
        if (e.getSource().getEntity() instanceof LivingEntity a && a.hasEffect(ModEffects.CUBED.get())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getEntity().hasEffect(ModEffects.CUBED.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        if (e.getEntity().hasEffect(ModEffects.CUBED.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock e) {
        if (e.getEntity().hasEffect(ModEffects.CUBED.get())) e.setCanceled(true);
    }

    /** Al morir no se pierde el poder. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        PowerData.copy(e.getOriginal(), e.getEntity());
    }
}
