package com.alterealidades;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Paquete del cliente al servidor: 0 = cambiar habilidad, 1 = usar habilidad. */
public class KeyPacket {
    public final int action;

    public KeyPacket(int action) {
        this.action = action;
    }

    public static void encode(KeyPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.action);
    }

    public static KeyPacket decode(FriendlyByteBuf buf) {
        return new KeyPacket(buf.readVarInt());
    }

    public static void handle(KeyPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p == null || !PowerData.has(p)) return;
            if (msg.action == 0) AbilityManager.cycle(p);
            else if (msg.action == 1) AbilityManager.use(p);
        });
        ctx.get().setPacketHandled(true);
    }
}
