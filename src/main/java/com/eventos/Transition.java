package com.eventos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Transición antes del TP: durante 2 segundos (40 ticks) el jugador ve la animación del tótem al usarse
 * pero con una MANZANA DORADA y con sonido de BEACON. La dibuja el propio mod en el cliente
 * (paquete AnimPacket -> ClientAnim), no hace falta ningún texture pack. Al terminar se hace el tp.
 */
public class Transition {
    public static final int TOTAL_TICKS = 40;   // la animación del tótem dura exactamente 40 ticks (2 s)

    private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.35F, 0.85F, 0.10F), 3.0F);

    private static class Entry {
        final UUID id;
        final BlockPos dest;
        final String type;
        int tick = 0;

        Entry(UUID id, BlockPos dest, String type) {
            this.id = id;
            this.dest = dest;
            this.type = type;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    public static void begin(ServerPlayer p, BlockPos dest, String type) {
        ENTRIES.add(new Entry(p.getUUID(), dest, type));
    }

    public static void cancelAll(MinecraftServer server) {
        for (Entry e : ENTRIES) cleanup(server, e);
        ENTRIES.clear();
    }

    public static void tick(MinecraftServer server) {
        if (ENTRIES.isEmpty()) return;
        EventData data = EventData.get(server);

        Iterator<Entry> it = ENTRIES.iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.id);
            if (p == null || !data.isActive() || !data.type.equals(e.type)) {
                cleanup(server, e);
                it.remove();
                continue;
            }

            e.tick++;
            if (e.tick == 1) startFx(p);

            if (e.tick >= TOTAL_TICKS) {
                finish(server, data, p, e);
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------ animación del tótem
    private static void startFx(ServerPlayer p) {
        // Congelar e invulnerabilizar durante la animación
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TOTAL_TICKS + 10, 255, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, TOTAL_TICKS + 10, 128, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, TOTAL_TICKS + 10, 10, false, false, false));

        // Animación de tótem con manzana dorada + beacon (la dibuja el mod en el cliente)
        if (Net.CHANNEL.isRemotePresent(p.connection.connection)) {
            Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new AnimPacket());
        } else {
            // Cliente sin el mod: animación normal del tótem como respaldo
            p.serverLevel().broadcastEntityEvent(p, (byte) 35);
        }
    }

    // ------------------------------------------------------------------ final
    private static void finish(MinecraftServer server, EventData data, ServerPlayer p, Entry e) {
        cleanup(server, e);
        if (p.isSpectator()) return;

        // Foto del jugador JUSTO antes del kit/tp
        data.players.put(p.getUUID(), EventData.Snapshot.capture(p));
        data.setDirty();

        ServerLevel overworld = server.overworld();
        EventManager.enter(p, overworld, e.dest, e.type.equals("UHC"));

        // Llegada: sonido + chispas en el destino
        overworld.playSound(null, e.dest, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.0F);
        overworld.sendParticles(GREEN, e.dest.getX() + 0.5, e.dest.getY() + 1.0, e.dest.getZ() + 0.5, 25, 0.6, 0.8, 0.6, 0.05);
        overworld.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.dest.getX() + 0.5, e.dest.getY() + 1.0, e.dest.getZ() + 0.5, 20, 0.8, 1.0, 0.8, 0.0);
    }

    private static void cleanup(MinecraftServer server, Entry e) {
        ServerPlayer p = server.getPlayerList().getPlayer(e.id);
        if (p != null) {
            p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            p.removeEffect(MobEffects.JUMP);
            p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        }
    }
}
