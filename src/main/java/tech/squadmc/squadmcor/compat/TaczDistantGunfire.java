package tech.squadmc.squadmcor.compat;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.modifier.custom.SilenceModifier;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.PacketDistributor;
import tech.squadmc.squadmcor.network.DistantGunfirePacket;
import tech.squadmc.squadmcor.network.ModNetworking;
import tech.squadmc.squadmcor.sound.DistantGunfire;

/**
 * Server: every round a TACZ gun fires is announced to players up to its caliber's range (300-500
 * blocks), except the shooter, who hears the gun itself. Suppressed guns send nothing: TACZ keeps
 * their sound within a few blocks and there is nothing to hear from afar.
 *
 * Uses the TACZ API, so this class is only loaded when TACZ is installed (see squadmc).
 */
public final class TaczDistantGunfire {

    private TaczDistantGunfire() {
    }

    public static void register() {
        // Lowest priority, cancelled events skipped: only rounds that are really fired.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, GunFireEvent.class, TaczDistantGunfire::onFire);
    }

    private static void onFire(GunFireEvent event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) return;
        LivingEntity shooter = event.getShooter();
        if (shooter == null || !(shooter.level() instanceof ServerLevel level)) return;
        ItemStack stack = event.getGunItemStack();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null || isSuppressed(shooter)) return;

        ResourceLocation ammo = TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
                .map(index -> index.getGunData().getAmmoId())
                .orElse(null);
        DistantGunfire.Caliber caliber = DistantGunfire.of(ammo);
        if (caliber == null) return;

        Vec3 pos = shooter.getEyePosition();
        ServerPlayer excluded = shooter instanceof ServerPlayer player ? player : null;
        ModNetworking.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                        excluded, pos.x, pos.y, pos.z, caliber.range, level.dimension())),
                new DistantGunfirePacket(caliber, pos, shooter.getId()));
    }

    /** Same check TACZ makes before choosing its suppressed fire sound. */
    private static boolean isSuppressed(LivingEntity shooter) {
        AttachmentCacheProperty cache = IGunOperator.fromLivingEntity(shooter).getCacheProperty();
        if (cache == null) return false;
        Pair<Integer, Boolean> silence = cache.getCache(SilenceModifier.ID);
        return silence != null && Boolean.TRUE.equals(silence.right());
    }
}
