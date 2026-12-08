package com.eventos;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Solo se ejecuta en el cliente: animación del tótem con manzana dorada y sonido de beacon. */
public class ClientAnim {

    public static void play() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        // Misma animación que el tótem (40 ticks), pero mostrando una manzana dorada
        mc.gameRenderer.displayItemActivation(new ItemStack(Items.GOLDEN_APPLE));
        // Partículas verdes/amarillas del tótem
        mc.particleEngine.createTrackingEmitter(mc.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
        // Sonido de beacon (en vez del del tótem)
        mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.0F, false);
    }
}
