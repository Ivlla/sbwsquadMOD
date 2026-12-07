package tech.squadmc.squadmcor.hud;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Rangefinder for the gunner sights: distance to the block the player looks at.
 *
 * The sights draw every frame, but the view only changes between ticks as far as a long ray
 * cast is concerned, so the result is kept for the rest of the tick (and partial frames reuse it).
 * Render thread only.
 */
public final class HudRangefinder {

    /** Shown when the ray cast fails. */
    public static final double FAILED = 999.0D;

    private static long cachedTick = Long.MIN_VALUE;
    private static double cachedRange;
    private static Player cachedPlayer;
    private static double cachedDistance;

    private HudRangefinder() {
    }

    /** Distance in blocks to the first block within {@code range}, or {@code range} if none. */
    public static double distance(Player player, double range) {
        long tick = player.level().getGameTime();
        if (tick == cachedTick && range == cachedRange && player == cachedPlayer) return cachedDistance;
        double distance;
        try {
            Vec3 eye = player.getEyePosition();
            BlockHitResult result = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(range)),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            distance = eye.distanceTo(result.getLocation());
        } catch (Exception e) {
            distance = FAILED;
        }
        cachedTick = tick;
        cachedRange = range;
        cachedPlayer = player;
        cachedDistance = distance;
        return distance;
    }
}
