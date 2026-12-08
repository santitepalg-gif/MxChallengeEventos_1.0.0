package com.eventos;

import net.minecraftforge.fml.common.Mod;

@Mod(EventosMXChallenge.MODID)
public class EventosMXChallenge {
    public static final String MODID = "eventosmxchallenge";

    public EventosMXChallenge() {
        Net.init();
        // Lo demás se registra con @Mod.EventBusSubscriber en EventHandlers
    }
}
