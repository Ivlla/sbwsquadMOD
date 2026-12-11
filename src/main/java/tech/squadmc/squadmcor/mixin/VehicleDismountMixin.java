package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.squadmc.squadmcor.dismount.VehicleDismount;

/**
 * То же для случая, когда VehicleEntity из SBW сам переопределяет выход (тогда миксин в Entity до него не
 * дойдёт). Если метода в VehicleEntity нет, миксин молча пропускается (require = 0).
 */
@Mixin(value = VehicleEntity.class, remap = false)
public abstract class VehicleDismountMixin {
    @Inject(method = {"getDismountLocationForPassenger", "m_7688_"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void squadmc$dismount(LivingEntity passenger, CallbackInfoReturnable<Vec3> cir) {
        Vec3 pos = VehicleDismount.locate((VehicleEntity) (Object) this, passenger);
        if (pos != null) cir.setReturnValue(pos);
    }
}
