package com.alterealidades.client;

import com.alterealidades.AlteraMod;
import com.alterealidades.KeyPacket;
import com.alterealidades.ModEffects;
import com.alterealidades.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AlteraMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean ok = mc.player != null && mc.screen == null && mc.player.hasEffect(ModEffects.POWER.get());
        while (ClientKeys.CYCLE.consumeClick()) {
            if (ok) ModNetwork.CHANNEL.sendToServer(new KeyPacket(0));
        }
        while (ClientKeys.USE.consumeClick()) {
            if (ok) ModNetwork.CHANNEL.sendToServer(new KeyPacket(1));
        }
    }

    @SubscribeEvent
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> e) {
        CubeRenderer.pre(e);
    }

    @SubscribeEvent
    public static void onRenderPost(RenderLivingEvent.Post<?, ?> e) {
        CubeRenderer.post(e);
    }
}
