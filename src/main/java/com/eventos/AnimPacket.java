package com.eventos;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: "muestra la animación de manzana dorada". Sin datos. */
public class AnimPacket {

    public AnimPacket() {
    }

    public static void encode(AnimPacket msg, FriendlyByteBuf buf) {
    }

    public static AnimPacket decode(FriendlyByteBuf buf) {
        return new AnimPacket();
    }

    public static void handle(AnimPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientAnim::play));
        ctx.get().setPacketHandled(true);
    }
}
