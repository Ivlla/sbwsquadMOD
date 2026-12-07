package tech.squadmc.squadmcor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.squadmc.squadmcor.client.sound.DistanceCurve;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Fades long-range sounds to silence over the last part of their range. OpenAL's inverse model
 * (set in {@link SoundChannelMixin}) never reaches zero on its own. Runs when a sound starts and,
 * for moving/looping sounds, every tick.
 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineDistanceMixin {

    /** Range of each playing sound as OpenAL got it at start; volume changes later don't move it. */
    @Unique
    private static final Map<SoundInstance, Float> squadmc$ranges = Collections.synchronizedMap(new WeakHashMap<>());

    @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F",
            at = @At("RETURN"), cancellable = true)
    private void squadmc$edgeFade(SoundInstance instance, CallbackInfoReturnable<Float> cir) {
        if (instance.isRelative() || instance.getAttenuation() != SoundInstance.Attenuation.LINEAR) return;
        Sound sound = instance.getSound();
        if (sound == null || sound == SoundManager.EMPTY_SOUND) return;

        Float range = squadmc$ranges.get(instance);
        if (range == null) {
            range = Math.max(instance.getVolume(), 1.0F) * sound.getAttenuationDistance();
            squadmc$ranges.put(instance, range);
        }
        if (!DistanceCurve.applies(range)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) return;
        Vec3 ear = mc.gameRenderer.getMainCamera().getPosition();
        double dx = instance.getX() - ear.x, dy = instance.getY() - ear.y, dz = instance.getZ() - ear.z;
        float distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        float fade = DistanceCurve.edgeFade(distance, range);
        if (fade < 1.0F) cir.setReturnValue(cir.getReturnValueF() * fade);
    }
}
