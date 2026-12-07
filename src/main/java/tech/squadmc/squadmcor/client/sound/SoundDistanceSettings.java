package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client settings for how far-away sounds are heard (config/squadmc-sound-client.toml).
 * Read from the sound thread too, so values fall back to defaults until the config has loaded.
 */
public final class SoundDistanceSettings {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue REALISTIC_FALLOFF;
    private static final ForgeConfigSpec.DoubleValue FULL_VOLUME_FRACTION;
    private static final ForgeConfigSpec.IntValue MIN_RANGE;
    private static final ForgeConfigSpec.BooleanValue SPATIALIZE_STEREO;
    private static final ForgeConfigSpec.DoubleValue ENGINE_RANGE_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue DISTANT_GUNFIRE;
    private static final ForgeConfigSpec.BooleanValue SOUND_TRAVEL_DELAY;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        REALISTIC_FALLOFF = b
                .comment("Natural distance falloff (-6 dB each time the distance doubles) for loud sounds:",
                        "vehicles, gunfire, explosions. false = vanilla linear falloff, which keeps far",
                        "sounds almost as loud as near ones (at half the range a sound is still at 50%).")
                .define("realisticFalloff", true);
        FULL_VOLUME_FRACTION = b
                .comment("Part of a sound's range within which it plays at full volume.",
                        "0.0625 = 1/16: a tank heard over 256 blocks is full up to 16 blocks, half at 32,",
                        "a quarter at 64, 1/8 at 128. Larger = far sounds louder, smaller = quieter.")
                .defineInRange("fullVolumeFraction", 0.0625, 0.01, 0.5);
        MIN_RANGE = b
                .comment("Only sounds heard further than this many blocks get the new falloff.",
                        "Vanilla sounds (16 blocks) stay as they are.")
                .defineInRange("minRange", 24, 0, 4096);
        SPATIALIZE_STEREO = b
                .comment("Play stereo sound files placed in the world as positional mono sources.",
                        "Without this OpenAL plays them with no direction and no distance falloff at all,",
                        "so a far vehicle sounds as if it were next to you, louder in one ear.")
                .define("spatializeStereo", true);
        ENGINE_RANGE_MULTIPLIER = b
                .comment("How far vehicle engines are heard, as a multiplier of the built-in ranges.",
                        "Standing: light 48, truck 64, APC 96, tank 128, helicopter 256 blocks;",
                        "moving: 1.5 times that, reached gradually over a few seconds.")
                .defineInRange("engineRangeMultiplier", 1.0, 0.25, 4.0);
        DISTANT_GUNFIRE = b
                .comment("Distant gunfire of TACZ guns: medium, far and very far sounds by caliber,",
                        "heard 300-500 blocks away. Suppressed guns are not heard from afar.")
                .define("distantGunfire", true);
        SOUND_TRAVEL_DELAY = b
                .comment("Sound travels at 343 m/s: far shots and explosions are heard after you see them",
                        "(about 1 s per 340 blocks).")
                .define("soundTravelDelay", true);
        SPEC = b.build();
    }

    private SoundDistanceSettings() {
    }

    public static boolean realisticFalloff() {
        try {
            return REALISTIC_FALLOFF.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static float fullVolumeFraction() {
        try {
            return FULL_VOLUME_FRACTION.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 0.0625F;
        }
    }

    public static int minRange() {
        try {
            return MIN_RANGE.get();
        } catch (IllegalStateException notLoaded) {
            return 24;
        }
    }

    public static float engineRangeMultiplier() {
        try {
            return ENGINE_RANGE_MULTIPLIER.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 1.0F;
        }
    }

    public static boolean soundTravelDelay() {
        try {
            return SOUND_TRAVEL_DELAY.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static boolean distantGunfire() {
        try {
            return DISTANT_GUNFIRE.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static boolean spatializeStereo() {
        try {
            return SPATIALIZE_STEREO.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }
}
