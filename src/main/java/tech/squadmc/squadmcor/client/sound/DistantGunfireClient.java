package tech.squadmc.squadmcor.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import tech.squadmc.squadmcor.sound.DistantGunfire;

import java.util.HashMap;
import java.util.Map;

/**
 * Plays an infantry gun's distant layers where the shot was fired.
 *
 * Within TACZ's own range (64 blocks) the gun's sound is heard; the medium layer fades in at its
 * edge, then medium, far and very far crossfade with distance, scaled to the caliber's range, and
 * the whole thing fades out at the range. The sound arrives late by the speed of sound and comes
 * from the shooter's direction (a positional source with the volume set here).
 */
public final class DistantGunfireClient {

    /** Blocks per tick (343 m/s). */
    private static final float SOUND_SPEED = 343F / 20F;
    /** TACZ's default fire sound range; the distant layers take over around it. */
    private static final float HANDOVER_START = 40F, HANDOVER_END = 64F;
    /** Crossfade points for a 500-block range, scaled to the caliber's range. */
    private static final float MID_FAR_START = 150F, MID_FAR_END = 220F;
    private static final float FAR_VERYFAR_START = 320F, FAR_VERYFAR_END = 400F;
    /** At most one distant shot per shooter this often (ticks): automatic fire far away blurs anyway. */
    private static final int MIN_INTERVAL = 2;

    private static final Map<Integer, Long> LAST_SHOT = new HashMap<>();
    private static final RandomSource RANDOM = RandomSource.create();

    private DistantGunfireClient() {
    }

    public static void play(DistantGunfire.Caliber caliber, Vec3 pos, int shooterId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !SoundDistanceSettings.distantGunfire()) return;
        if (mc.player.getId() == shooterId) return;

        float range = caliber.range;
        float d = (float) mc.gameRenderer.getMainCamera().getPosition().distanceTo(pos);
        if (d >= range) return;

        long now = mc.level.getGameTime();
        if (LAST_SHOT.size() > 256) LAST_SHOT.values().removeIf(t -> now - t > 200);
        Long last = LAST_SHOT.get(shooterId);
        if (last != null && now - last < MIN_INTERVAL) return;
        LAST_SHOT.put(shooterId, now);

        float s = range / 500F;
        float medium = ramp(d, HANDOVER_START, HANDOVER_END) * (1F - ramp(d, MID_FAR_START * s, MID_FAR_END * s));
        float far = ramp(d, MID_FAR_START * s, MID_FAR_END * s) * (1F - ramp(d, FAR_VERYFAR_START * s, FAR_VERYFAR_END * s));
        float veryFar = ramp(d, FAR_VERYFAR_START * s, FAR_VERYFAR_END * s);

        // Louder close in, fading to nothing at the range; the layers carry the distance colour.
        float gain = caliber.loudness * Mth.clamp(1F - 0.55F * (d - HANDOVER_END) / (range - HANDOVER_END), 0.45F, 1F)
                * (1F - ramp(d, range * 0.85F, range));
        int delay = Math.round(d / SOUND_SPEED);
        float pitch = 0.96F + RANDOM.nextFloat() * 0.08F;

        layer(mc, caliber, "medium", medium * gain, pitch, pos, delay);
        layer(mc, caliber, "far", far * gain, pitch, pos, delay);
        layer(mc, caliber, "superfar", veryFar * gain, pitch, pos, delay);
    }

    private static void layer(Minecraft mc, DistantGunfire.Caliber caliber, String layer, float volume, float pitch,
                              Vec3 pos, int delay) {
        if (volume < 0.02F) return;
        SoundInstance sound = new SimpleSoundInstance(caliber.sound(layer), SoundSource.PLAYERS, Math.min(volume, 1F),
                pitch, RANDOM, false, 0, SoundInstance.Attenuation.NONE, pos.x, pos.y, pos.z, false);
        if (delay > 0) mc.getSoundManager().playDelayed(sound, delay);
        else mc.getSoundManager().play(sound);
    }

    /** 0 below a, 1 above b, linear between. */
    private static float ramp(float x, float a, float b) {
        if (x <= a) return 0F;
        if (x >= b) return 1F;
        return (x - a) / (b - a);
    }
}
