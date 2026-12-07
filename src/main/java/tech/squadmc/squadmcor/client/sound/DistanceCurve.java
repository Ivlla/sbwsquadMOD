package tech.squadmc.squadmcor.client.sound;

/**
 * Distance falloff of positional sounds with a long range.
 *
 * Vanilla uses OpenAL's linear model: gain = 1 - d / range. Hearing works in decibels, so a linear
 * curve sounds almost flat: a tank 128 blocks away on a 256-block range plays at 50% (-6 dB), as
 * loud as if it were a few metres away. Here OpenAL's inverse model is used instead (-6 dB per
 * doubling of distance, like real sound), full volume up to {@link #reference}, and the last
 * part of the range fades to silence on the Java side so the sound still ends at its range.
 *
 * {@link tech.squadmc.squadmcor.mixin.SoundChannelMixin} sets the OpenAL part,
 * {@link tech.squadmc.squadmcor.mixin.SoundEngineDistanceMixin} the edge fade.
 */
public final class DistanceCurve {

    /** Part of the range after which the sound fades out to zero at the range. */
    private static final float FADE_START = 0.8F;

    private DistanceCurve() {
    }

    /** Whether a sound with this range (blocks) uses the new curve. */
    public static boolean applies(float range) {
        return SoundDistanceSettings.realisticFalloff() && range > SoundDistanceSettings.minRange();
    }

    /** Distance within which the sound plays at full volume. */
    public static float reference(float range) {
        return Math.max(1F, range * SoundDistanceSettings.fullVolumeFraction());
    }

    /** OpenAL AL_INVERSE_DISTANCE_CLAMPED with rolloff 1. */
    public static float openAlGain(float distance, float range) {
        float ref = reference(range);
        float d = Math.min(Math.max(distance, ref), Math.max(range, ref));
        return ref / d;
    }

    /** Smooth fade from 1 at {@link #FADE_START} of the range to 0 at the range. */
    public static float edgeFade(float distance, float range) {
        if (range <= 0F) return 0F;
        float t = distance / range;
        if (t <= FADE_START) return 1F;
        if (t >= 1F) return 0F;
        float x = (t - FADE_START) / (1F - FADE_START);
        return 1F - x * x * (3F - 2F * x);
    }

    /** Total gain at a distance, as heard: the new curve or vanilla's linear one. */
    public static float gain(float distance, float range) {
        if (range <= 0F) return 0F;
        if (applies(range)) return openAlGain(distance, range) * edgeFade(distance, range);
        return Math.max(0F, 1F - distance / range);
    }
}
