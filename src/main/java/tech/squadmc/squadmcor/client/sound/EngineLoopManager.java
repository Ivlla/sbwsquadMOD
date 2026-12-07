package tech.squadmc.squadmcor.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.WeakHashMap;

/**
 * Engine loop of one vehicle type: keeps one idle or moving loop per vehicle, interior or exterior,
 * and crossfades to a new loop when either changes. Shared by every vehicle's *SoundManager.
 *
 * @param <V> vehicle type
 * @param <S> its engine loop sound
 */
@OnlyIn(Dist.CLIENT)
public final class EngineLoopManager<V extends Entity, S extends TickableSoundInstance & EngineLoopManager.Loop> {

    /** An engine loop sound: idle or moving, heard from inside or outside, fades out when replaced. */
    public interface Loop {
        boolean isIdle();

        boolean isFirstPerson();

        boolean isFadingOut();

        void startFadeOut();
    }

    @FunctionalInterface
    public interface Factory<V, S> {
        S create(V vehicle, boolean isFirstPerson, boolean isIdle);
    }

    /** Below this horizontal speed² a vehicle counts as standing (hysteresis below). */
    private static final double START_IDLE = 0.005;
    private static final double STAY_IDLE = 0.008;
    private static final double STAY_MOVING = 0.002;

    private final WeakHashMap<V, S> activeSounds = new WeakHashMap<>();
    private final Factory<V, S> factory;

    public EngineLoopManager(Factory<V, S> factory) {
        this.factory = factory;
    }

    /** Call every client tick for each vehicle of this type. */
    public void update(V vehicle, boolean engineStarted) {
        if (vehicle.isRemoved() || !vehicle.isAlive() || !engineStarted) {
            S sound = activeSounds.remove(vehicle);
            if (sound != null) sound.startFadeOut();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        boolean isFirstPerson = mc.player != null && mc.player.getVehicle() == vehicle;
        double speedSqr = vehicle.getDeltaMovement().horizontalDistanceSqr();

        S current = activeSounds.get(vehicle);
        boolean isIdle;
        if (current == null) {
            isIdle = speedSqr < START_IDLE;
        } else {
            isIdle = current.isIdle() ? speedSqr < STAY_IDLE : speedSqr < STAY_MOVING;
        }

        if (current == null || current.isStopped()
                || current.isFirstPerson() != isFirstPerson || current.isIdle() != isIdle) {
            if (current != null && !current.isFadingOut()) current.startFadeOut();
            S sound = factory.create(vehicle, isFirstPerson, isIdle);
            activeSounds.put(vehicle, sound);
            mc.getSoundManager().play(sound);
        }
    }
}
