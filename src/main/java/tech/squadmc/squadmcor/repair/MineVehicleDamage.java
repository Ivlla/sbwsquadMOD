package tech.squadmc.squadmcor.repair;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = "squadmc") // твой modid
public final class MineVehicleDamage {
    private static final Logger LOG = LogUtils.getLogger();
    private static final TagKey<EntityType<?>> MINES = TagKey.create(
            Registries.ENTITY_TYPE, new ResourceLocation("superbwarfare", "mine"));
    private static boolean busy; // защита от рекурсии, только серверный поток

    private MineVehicleDamage() {}

    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide || busy) return;
        if (!(event.getExplosion() instanceof CustomExplosion explosion)) return;

        Entity source = explosion.getDirectSourceEntity();
        if (source == null || !source.getType().is(MINES)) source = explosion.getIndirectSourceEntity();
        if (source == null || !source.getType().is(MINES)) return;

        busy = true;
        try {
            double range = Math.max(0.0D, explosion.getRadius() * 2.0D);
            if (range <= 0.0D) return;

            Vec3 c = explosion.getPosition();
            AABB area = new AABB(c.x - range, c.y - range, c.z - range, c.x + range, c.y + range, c.z + range);
            List<VehicleEntity> vehicles = new ArrayList<>(level.getEntitiesOfClass(VehicleEntity.class, area,
                    v -> v.isAlive() && !v.isWreck() && v.distanceToSqr(c) <= range * range));

            for (VehicleEntity vehicle : vehicles) {
                try {
                    breakVehicle(vehicle);
                } catch (Exception | LinkageError e) {
                    LOG.error("squadmcor: cannot break vehicle {}", vehicle, e);
                }
            }
        } catch (Exception | LinkageError e) {
            LOG.error("squadmcor: mine vehicle damage failed", e);
        } finally {
            busy = false;
        }
    }

    private static void breakVehicle(VehicleEntity vehicle) {
        var computed = vehicle.computed();
        if (computed == null) return;
        EngineType type = computed.getEngineType();

        if (type == EngineType.WHEEL) {
            int left = Math.min(WheelLoss.wheelsOnSide(vehicle, true), 16);
            int right = Math.min(WheelLoss.wheelsOnSide(vehicle, false), 16);
            for (int i = 0; i < left && vehicle.getLeftWheelMaxHealth() > 0.0F; i++) {
                vehicle.setLeftWheelHealth(0.0F);
                WheelLoss.update(vehicle);
            }
            for (int i = 0; i < right && vehicle.getRightWheelMaxHealth() > 0.0F; i++) {
                vehicle.setRightWheelHealth(0.0F);
                WheelLoss.update(vehicle);
            }
        } else if (type == EngineType.TRACK) {
            if (vehicle.getLeftWheelMaxHealth() > 0.0F) {
                vehicle.setLeftWheelHealth(0.0F);
                vehicle.setLeftWheelDamaged(true);
            }
            if (vehicle.getRightWheelMaxHealth() > 0.0F) {
                vehicle.setRightWheelHealth(0.0F);
                vehicle.setRightWheelDamaged(true);
            }
        }
    }
}