package tech.squadmc.squadmcor.dismount;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.squadmc;

import java.util.Map;

/**
 * Свой выход из техники.
 * Танки, МТЛБ и т.п.: сзади. БТР-80/82: нечётные места слева по центру, чётные справа.
 * Координаты локальные: x+ - левый борт, z+ - вперёд.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID)
public final class VehicleDismount {
    private static final Map<String, Double> REAR = Map.ofEntries(
            Map.entry("mtlb", -4.6D),
            Map.entry("mtlb_zu23", -4.6D),
            Map.entry("m1a2", -5.9D),
            Map.entry("leopard_2a7v", -5.6D),
            Map.entry("t80", -5.0D),
            Map.entry("t72av", -5.9D),
            Map.entry("t64", -5.9D),
            Map.entry("puma", -5.5D),
            Map.entry("marder1a3", -4.5D),
            Map.entry("bmp2", -5.1D),
            Map.entry("stryker_mgs", -4.7D));
    private static final Map<String, Double> BTR_SIDE = Map.of("btr80", 2.4D, "btr82", 2.3D);
    private static final double[] SPREAD = {0.0, 0.7, -0.7};

    private static final String SEAT_KEY = "squadmcExitSeat";

    private VehicleDismount() {}

    /** Запоминаем место ДО выхода: в locate() игрока в списке мест уже нет. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rememberSeat(EntityMountEvent event) {
        if (!event.isDismounting() || !(event.getEntityBeingMounted() instanceof VehicleEntity vehicle)) return;
        int seat = vehicle.getSeatIndex(event.getEntityMounting());
        if (seat >= 0) event.getEntityMounting().getPersistentData().putInt(SEAT_KEY, seat);
    }

    public static Vec3 locate(VehicleEntity vehicle, LivingEntity passenger) {
        String id = EntityType.getKey(vehicle.getType()).getPath();
        int seat = vehicle.getSeatIndex(passenger);
        if (seat < 0) seat = passenger.getPersistentData().getInt(SEAT_KEY);
        double x;
        double z;
        if (REAR.containsKey(id)) {
            x = SPREAD[seat % SPREAD.length];
            z = REAR.get(id);
        } else if (BTR_SIDE.containsKey(id)) {
            x = (seat % 2 == 0) ? BTR_SIDE.get(id) : -BTR_SIDE.get(id);
            z = 0.0D;
        } else {
            return null;
        }
        double yaw = Math.toRadians(vehicle.getYRot());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double lx = Math.cos(yaw), lz = Math.sin(yaw);
        double wx = vehicle.getX() + lx * x + fx * z;
        double wz = vehicle.getZ() + lz * x + fz * z;

        for (double dy : new double[]{0.1D, 0.6D, 1.2D, 2.0D}) {
            Vec3 pos = new Vec3(wx, vehicle.getY() + dy, wz);
            var box = passenger.getDimensions(Pose.STANDING).makeBoundingBox(pos);
            if (vehicle.level().noCollision(passenger, box)) return pos;
        }
        return null;
    }
}

