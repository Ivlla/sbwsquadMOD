package tech.squadmc.squadmcor.client.sound;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import tech.squadmc.squadmcor.heli.entity.vehicle.engine.EngineControl;

/**
 * How far a vehicle's engine can be heard, in blocks.
 *
 * Vanilla fixes a sound's range when it starts playing, from its volume at that moment, and later
 * volume changes only affect loudness. Engine sounds start nearly silent to fade in, so their range
 * has to be set on the {@link Sound} itself rather than through volume.
 */
public final class EngineAudibleRange {

    /** Idle ranges in blocks; a moving vehicle is heard MOVING_MULTIPLIER times further. */
    private static final int LIGHT = 48;
    private static final int TRUCK = 64;
    private static final int APC = 96;
    private static final int TANK = 128;
    private static final int HELICOPTER = 256;
    private static final float MOVING_MULTIPLIER = 1.5F;
    private static final double MOVING_SPEED = 0.07;
    /**
     * How fast the range follows the vehicle's speed, per tick: it grows to the moving range over
     * ~4 s after the vehicle sets off and shrinks back over ~6 s after it stops, so listeners at the
     * edge hear the engine come and go gradually instead of switching on at once.
     */
    private static final float RANGE_RISE_PER_TICK = 1F / 80F;
    private static final float RANGE_FALL_PER_TICK = 1F / 120F;

    /** Smoothed 0 (standing) .. 1 (moving) per vehicle. Client thread only. */
    private static final java.util.Map<VehicleEntity, Motion> MOTION = new java.util.WeakHashMap<>();

    private static final class Motion {
        float value;
        int tick;
    }

    private static final String[] LIGHT_IDS = {"humvee", "toyota", "uaz", "fenek", "gaz_tigr", "motuo", "motorboat", "rg_33"};
    private static final String[] TRUCK_IDS = {"fmtv", "kamaz", "m939", "man_hx", "ural", "grad"};
    private static final String[] TANK_IDS = {"m1a2", "leopard", "t64", "t72", "t80", "sprut"};

    private EngineAudibleRange() {
    }

    /** A sound whose audible range depends on its vehicle. */
    public interface Source {
        /** @return range in blocks, or 0 to leave the sound's own range alone. */
        int audibleRange();

        /** Extra gain applied on top of the sound's volume. */
        default float rangeGain() {
            return 1F;
        }
    }

    /** Range by vehicle type (from its id), cached: read on every sound tick. */
    private static final java.util.Map<EntityType<?>, Integer> TYPE_RANGES = new java.util.concurrent.ConcurrentHashMap<>();

    public static int idleRange(VehicleEntity vehicle) {
        return Math.max(1, Math.round(baseRange(vehicle) * SoundDistanceSettings.engineRangeMultiplier()));
    }

    private static int baseRange(VehicleEntity vehicle) {
        if (EngineControl.isHelicopter(vehicle)) return HELICOPTER;
        return TYPE_RANGES.computeIfAbsent(vehicle.getType(), EngineAudibleRange::typeRange);
    }

    private static int typeRange(EntityType<?> type) {
        String id = EntityType.getKey(type).getPath();
        if (matches(id, TANK_IDS)) return TANK;
        if (matches(id, LIGHT_IDS)) return LIGHT;
        if (matches(id, TRUCK_IDS)) return TRUCK;
        return APC;
    }

    public static int movingRange(VehicleEntity vehicle) {
        return Math.round(idleRange(vehicle) * MOVING_MULTIPLIER);
    }

    /**
     * OpenAL range of an engine loop. Idle and moving loops both play at the moving range; how far
     * they are actually heard follows {@link #idleGain}, which grows smoothly with speed. (Giving the
     * idle loop the idle range made the range jump the moment the vehicle set off.)
     */
    public static int range(VehicleEntity vehicle, boolean idle) {
        return movingRange(vehicle);
    }

    private static boolean matches(String id, String[] prefixes) {
        for (String prefix : prefixes) {
            if (id.startsWith(prefix)) return true;
        }
        return false;
    }

    /**
     * For an engine sound that plays at the moving range: gain that narrows it to the range the
     * vehicle is heard at right now, between the idle and moving range, following the same falloff
     * curve the sound engine uses. The range moves smoothly (see {@link #motion}).
     */
    public static float idleGain(VehicleEntity vehicle) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 1F;
        float moving = motion(vehicle);
        if (moving >= 1F) return 1F;
        int movingRange = movingRange(vehicle);
        float range = Mth.lerp(moving, idleRange(vehicle), movingRange);
        float distance = (float) mc.gameRenderer.getMainCamera().getPosition().distanceTo(vehicle.position());
        float atMoving = DistanceCurve.gain(distance, movingRange);
        if (atMoving <= 0F) return 1F;
        return Mth.clamp(DistanceCurve.gain(distance, range) / atMoving, 0F, 1F);
    }

    /** Smoothed 0..1: how much the vehicle counts as moving. Updated once per vehicle tick. */
    public static float motion(VehicleEntity vehicle) {
        float target = (float) Mth.clamp(vehicle.getDeltaMovement().length() / MOVING_SPEED, 0.0, 1.0);
        Motion m = MOTION.get(vehicle);
        if (m == null) {
            m = new Motion();
            m.value = target;
            m.tick = vehicle.tickCount;
            MOTION.put(vehicle, m);
            return m.value;
        }
        int ticks = vehicle.tickCount - m.tick;
        if (ticks > 0) {
            m.tick = vehicle.tickCount;
            float step = (target > m.value ? RANGE_RISE_PER_TICK : RANGE_FALL_PER_TICK) * Math.min(ticks, 200);
            m.value = target > m.value ? Math.min(target, m.value + step) : Math.max(target, m.value - step);
        } else if (ticks < 0) {
            m.tick = vehicle.tickCount;
        }
        return m.value;
    }

    /** Same sound file and settings, heard over {@code range} blocks. */
    public static Sound withRange(Sound sound, int range, float volume) {
        if (sound == null || sound == SoundManager.EMPTY_SOUND) return sound;
        // Vanilla multiplies the attenuation distance by volumes above 1.
        int distance = Math.max(1, Math.round(range / Math.max(volume, 1F)));
        return new Sound(sound.getLocation().toString(), sound.getVolume(), sound.getPitch(), sound.getWeight(),
                sound.getType(), sound.shouldStream(), sound.shouldPreload(), distance);
    }

    /** A one-shot engine sound, such as starting up, at a vehicle's idle range. */
    public static final class OneShot extends SimpleSoundInstance implements Source {
        private final int range;

        public OneShot(VehicleEntity vehicle, ResourceLocation sound, SoundSource source, float volume, RandomSource random) {
            super(sound, source, volume, 1F, random, false, 0, SoundInstance.Attenuation.LINEAR,
                    vehicle.getX(), vehicle.getY(), vehicle.getZ(), false);
            this.range = idleRange(vehicle);
        }

        @Override
        public int audibleRange() {
            return this.range;
        }
    }
}
