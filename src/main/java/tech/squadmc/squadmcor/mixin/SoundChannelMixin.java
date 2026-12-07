package tech.squadmc.squadmcor.mixin;

import com.mojang.blaze3d.audio.Channel;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.squadmc.squadmcor.client.sound.DistanceCurve;
import tech.squadmc.squadmcor.client.sound.SoundDistanceSettings;

/**
 * OpenAL source setup (runs on the sound thread).
 *
 * 1. Long-range sounds get the inverse distance model instead of vanilla's linear one
 *    (see {@link DistanceCurve}).
 * 2. Stereo files placed in the world are spatialized. OpenAL Soft never pans or attenuates a
 *    multi-channel source by default: a stereo engine or gunshot file plays at full volume, with its
 *    own left/right balance, wherever the vehicle is. AL_SOFT_source_spatialize downmixes it to mono
 *    and positions it like any other sound. Head-relative sounds (1P, cockpit, UI, music) keep stereo.
 */
@Mixin(Channel.class)
public abstract class SoundChannelMixin {

    @Unique private static final int AL_DISTANCE_MODEL = 0xD000;
    @Unique private static final int AL_INVERSE_DISTANCE_CLAMPED = 0xD002;
    @Unique private static final int AL_REFERENCE_DISTANCE = 0x1020;
    @Unique private static final int AL_ROLLOFF_FACTOR = 0x1021;
    @Unique private static final int AL_MAX_DISTANCE = 0x1023;
    /** AL_SOFT_source_spatialize. */
    @Unique private static final int AL_SOURCE_SPATIALIZE_SOFT = 0x1214;
    @Unique private static final int AL_AUTO_SOFT = 0x0002;

    @Unique private static volatile Boolean squadmc$spatializeSupported;

    @Shadow @Final private int source;

    @Inject(method = "linearAttenuation", at = @At("TAIL"))
    private void squadmc$distanceCurve(float range, CallbackInfo ci) {
        if (!DistanceCurve.applies(range)) return;
        AL10.alSourcei(this.source, AL_DISTANCE_MODEL, AL_INVERSE_DISTANCE_CLAMPED);
        AL10.alSourcef(this.source, AL_REFERENCE_DISTANCE, DistanceCurve.reference(range));
        AL10.alSourcef(this.source, AL_ROLLOFF_FACTOR, 1.0F);
        AL10.alSourcef(this.source, AL_MAX_DISTANCE, range);
    }

    /** setRelative is the last call when a sound starts, after position and attenuation. */
    @Inject(method = "setRelative", at = @At("TAIL"))
    private void squadmc$spatialize(boolean relative, CallbackInfo ci) {
        if (!SoundDistanceSettings.spatializeStereo() || !squadmc$supported()) return;
        AL10.alSourcei(this.source, AL_SOURCE_SPATIALIZE_SOFT, relative ? AL_AUTO_SOFT : AL10.AL_TRUE);
    }

    @Unique
    private static boolean squadmc$supported() {
        Boolean supported = squadmc$spatializeSupported;
        if (supported == null) {
            supported = AL10.alIsExtensionPresent("AL_SOFT_source_spatialize");
            squadmc$spatializeSupported = supported;
        }
        return supported;
    }
}
