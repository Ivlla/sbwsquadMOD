package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = VehicleEngineUtils.class, remap = false)
public abstract class VehicleEngineUtilsMixin {

    @ModifyConstant(method = "wheelEngine", constant = @Constant(floatValue = 0.975F))
    private static float squadmc$oneSidePower(float original) {
        return tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.get() ? original : 0.992F;
    }

    @ModifyConstant(method = "wheelEngine", constant = @Constant(floatValue = 0.93F, ordinal = 1))
    private static float squadmc$bothSidesPower(float original) {
        return tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.get() ? original : 0.985F;
    }

    @ModifyConstant(method = "wheelEngine", constant = @Constant(intValue = 3), require = 0)
    private static int squadmc$leftPull(int original) {
        return tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.get() ? original : 1;
    }

    @ModifyConstant(method = "wheelEngine", constant = @Constant(intValue = -3), require = 0)
    private static int squadmc$rightPull(int original) {
        return tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.get() ? original : -1;
    }
}

