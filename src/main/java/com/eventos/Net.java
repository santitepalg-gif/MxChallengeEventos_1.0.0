package com.eventos;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Net {
    private static final String PROTOCOL = "1";

    // Acepta clientes con o sin el mod (los que no lo tengan usan la animación normal del tótem)
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(EventosMXChallenge.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(v -> true)
            .serverAcceptedVersions(v -> true)
            .simpleChannel();

    public static void init() {
        CHANNEL.registerMessage(0, AnimPacket.class, AnimPacket::encode, AnimPacket::decode, AnimPacket::handle);
    }
}
