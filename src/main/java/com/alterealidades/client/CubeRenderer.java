package com.alterealidades.client;

import com.alterealidades.CubedEffect;
import com.alterealidades.ModEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RenderLivingEvent;

/**
 * Animacion de la habilidad 1 (7 s = 140 ticks):
 *  0-12 el cuerpo se encoge hasta ser un cubo, 12-28 el cubo tiembla,
 *  28-55 se desmorona en 8 trozos, 55-108 los trozos yacen en el suelo,
 *  108-124 los trozos se juntan, 124-140 el cubo se encoge y el cuerpo reaparece.
 */
public final class CubeRenderer {
    private static final BlockState[] BLOCKS = {
            Blocks.RED_CONCRETE.defaultBlockState(),
            Blocks.REDSTONE_BLOCK.defaultBlockState(),
            Blocks.NETHER_WART_BLOCK.defaultBlockState(),
            Blocks.RED_NETHER_BRICKS.defaultBlockState()
    };
    private static final Set<LivingEntity> SCALED = Collections.newSetFromMap(new IdentityHashMap<>());

    private CubeRenderer() {}

    private static float ease(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    public static void pre(RenderLivingEvent.Pre<?, ?> e) {
        LivingEntity ent = e.getEntity();
        MobEffectInstance inst = ent.getEffect(ModEffects.CUBED.get());
        if (inst == null) return;

        float t = Mth.clamp(CubedEffect.DURATION - inst.getDuration() + e.getPartialTick(), 0f, CubedEffect.DURATION);
        float size = Mth.clamp(ent.getBbHeight() * 0.3f, 0.3f, 1.0f);

        float cs = 1f;       // escala del cubo
        float spread = 0f;   // 0 = juntos, 1 = esparcidos por el suelo
        float arc = 0f;      // salto de los trozos
        float shake = 0f;
        float modelScale = 0f;

        if (t < 12f) {
            cs = ease(t / 12f);
            modelScale = 1f - cs;
        } else if (t < 28f) {
            shake = (t - 12f) / 16f;
        } else if (t < 55f) {
            float q = (t - 28f) / 27f;
            spread = 1f - (1f - q) * (1f - q);
            arc = Mth.sin(Mth.PI * q);
        } else if (t < 108f) {
            spread = 1f;
        } else if (t < 124f) {
            float g = (t - 108f) / 16f;
            spread = 1f - ease(g);
            arc = Mth.sin(Mth.PI * g);
        } else {
            float f = (t - 124f) / 16f;
            cs = 1f - ease(f);
            modelScale = ease(f);
        }

        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();

        if (cs > 0.01f) {
            ps.pushPose();
            if (shake > 0f) {
                ps.translate(0, size / 2f, 0);
                ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 1.8f) * 6f * shake));
                ps.translate(0, -size / 2f, 0);
            }
            for (int i = 0; i < 8; i++) {
                RandomSource r = RandomSource.create(ent.getId() * 7919L + i * 104729L);
                float ang = r.nextFloat() * Mth.TWO_PI;
                float dist = size * (0.9f + r.nextFloat() * 1.4f);
                float rx = (r.nextFloat() - 0.5f) * 360f;
                float ry = (r.nextFloat() - 0.5f) * 360f;
                float rz = (r.nextFloat() - 0.5f) * 360f;

                float sx = (i & 1) == 0 ? -1f : 1f;
                float sy = (i & 2) == 0 ? -1f : 1f;
                float sz = (i & 4) == 0 ? -1f : 1f;
                float pieceSize = size * 0.5f * cs;

                float cx = sx * size * 0.25f * cs;
                float cy = size * 0.5f * cs + sy * size * 0.25f * cs;
                float cz = sz * size * 0.25f * cs;
                float tx = Mth.cos(ang) * dist;
                float tz = Mth.sin(ang) * dist;
                float ty = size * 0.25f;

                float x = Mth.lerp(spread, cx, tx);
                float y = Mth.lerp(spread, cy, ty) + arc * size * 0.9f;
                float z = Mth.lerp(spread, cz, tz);

                ps.pushPose();
                ps.translate(x, y, z);
                ps.mulPose(Axis.YP.rotationDegrees(ry * spread));
                ps.mulPose(Axis.XP.rotationDegrees(rx * spread));
                ps.mulPose(Axis.ZP.rotationDegrees(rz * spread));
                ps.scale(pieceSize, pieceSize, pieceSize);
                ps.translate(-0.5, -0.5, -0.5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                        BLOCKS[i % BLOCKS.length], ps, buf, light, OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
            ps.popPose();
        }

        if (modelScale > 0.002f) {
            ps.pushPose();
            ps.scale(modelScale, modelScale, modelScale);
            SCALED.add(ent);
        } else {
            e.setCanceled(true);
        }
    }

    public static void post(RenderLivingEvent.Post<?, ?> e) {
        if (SCALED.remove(e.getEntity())) {
            e.getPoseStack().popPose();
        }
    }
}
