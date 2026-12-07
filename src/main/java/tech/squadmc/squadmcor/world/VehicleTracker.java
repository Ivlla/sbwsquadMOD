package tech.squadmc.squadmcor.world;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.squadmc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The vehicles loaded in each level, so per-tick code walks a handful of vehicles instead of
 * every entity in the world (mobs, items, arrows, projectiles...).
 *
 * Server levels and the client level are kept apart: in singleplayer the server and the client
 * run on different threads, and each side only touches its own sets.
 * Weak references keep a vehicle that never got a leave event (a crash mid-unload) from leaking.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID)
public final class VehicleTracker {

    /** Server thread only. */
    private static final Map<Level, Set<VehicleEntity>> SERVER = new WeakHashMap<>();
    /** Client thread only. */
    private static final Map<Level, Set<VehicleEntity>> CLIENT = new WeakHashMap<>();

    private VehicleTracker() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof VehicleEntity vehicle)) return;
        Level level = event.getLevel();
        sides(level).computeIfAbsent(level, l -> Collections.newSetFromMap(new WeakHashMap<>())).add(vehicle);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof VehicleEntity vehicle)) return;
        Set<VehicleEntity> set = sides(event.getLevel()).get(event.getLevel());
        if (set != null) set.remove(vehicle);
    }

    private static Map<Level, Set<VehicleEntity>> sides(Level level) {
        return level.isClientSide() ? CLIENT : SERVER;
    }

    /**
     * Loaded, not removed vehicles of a level. A copy, so the caller may add, remove or replace
     * vehicles while looping over it. Call from that level's own thread.
     */
    public static List<VehicleEntity> vehicles(Level level) {
        Set<VehicleEntity> set = sides(level).get(level);
        if (set == null || set.isEmpty()) return List.of();
        List<VehicleEntity> list = new ArrayList<>(set.size());
        for (VehicleEntity vehicle : set) {
            if (vehicle != null && !vehicle.isRemoved()) list.add(vehicle);
        }
        return list;
    }
}
