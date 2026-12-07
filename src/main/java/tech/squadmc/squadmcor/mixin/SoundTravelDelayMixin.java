package tech.squadmc.squadmcor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.squadmc.squadmcor.client.sound.SoundDistanceSettings;

/**
 * Sound takes time to arrive: a shot or explosion 340 blocks away is seen at once and heard a
 * second later. Every one-shot sound placed in the world (SBW gunfire and explosions sent by the
 * server, vanilla explosions, MTS effects, TACZ gunshots...) that starts immediately is postponed
 * by its travel time at 343 m/s.
 *
 * Left alone: head-relative sounds (UI, music, first person), sounds closer than one tick of
 * travel (~17 blocks), looping and entity-following sounds (engines, mobs), and sounds that are
 * already scheduled with playDelayed - this mod's layered weapon sounds compute the same delay
 * themselves, and a delayed sound later starts through SoundEngine, not through here.
 */
@Mixin(SoundManager.class)
public abstract class SoundTravelDelayMixin {

    /** Blocks per tick (343 m/s, 1 block = 1 m). */
    @Unique
    private static final double SQUADMC$SPEED = 343.0 / 20.0;
    /** Longest delay; anything further would be out of hearing range anyway. */
    @Unique
    private static final int SQUADMC$MAX_DELAY = 100;

    @Shadow
    public abstract void playDelayed(SoundInstance sound, int delay);

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void squadmc$travelDelay(SoundInstance sound, CallbackInfo ci) {
        if (sound == null || sound.isRelative() || !SoundDistanceSettings.soundTravelDelay()) return;
        if (sound instanceof TickableSoundInstance && !squadmc$isOneShotTracker(sound)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer == null) return;
        Vec3 ear = mc.gameRenderer.getMainCamera().getPosition();
        double dx = sound.getX() - ear.x, dy = sound.getY() - ear.y, dz = sound.getZ() - ear.z;
        int delay = (int) Math.min(SQUADMC$MAX_DELAY, Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz) / SQUADMC$SPEED));
        if (delay < 1) return;
        ci.cancel();
        this.playDelayed(sound, delay);
    }

    /** TACZ's 3P gunshot follows the shooter while it plays, but it is still a single shot. */
    @Unique
    private static boolean squadmc$isOneShotTracker(SoundInstance sound) {
        return sound.getClass().getName().startsWith("com.tacz.guns.client.sound.");
    }
}
