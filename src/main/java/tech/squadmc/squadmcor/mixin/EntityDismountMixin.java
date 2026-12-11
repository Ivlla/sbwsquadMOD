package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.squadmc.squadmcor.dismount.VehicleDismount;

/** Выход из техники по правилам мода (см. VehicleDismount), если SBW сам не переопределил метод. */
@Mixin(Entity.class)
public abstract class EntityDismountMixin {
    @Inject(method = "getDismountLocationForPassenger", at = @At("HEAD"), cancellable = true)
    private void squadmc$dismount(LivingEntity passenger, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof VehicleEntity vehicle)) return;
        Vec3 pos = VehicleDismount.locate(vehicle, passenger);
        if (pos != null) cir.setReturnValue(pos);
    }
}
