package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Родная панель SBW слева снизу (шкалы энергии и здоровья техники и надпись "N KM/H") остаётся только
 * в креативе. Её заменяют кольца и спидометр из client.hud.
 */
@Mixin(value = VehicleHudOverlay.class, remap = false)
public abstract class VehicleHudLegacyBarsMixin {

    private static boolean squadmc$creative() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.isCreative();
    }

    /** Все вызовы preciseBlit внутри render() рисуют только эти две шкалы с иконками. */
    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lcom/atsuishio/superbwarfare/client/RenderHelper;preciseBlit(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;FFFFFFFFF)V"))
    private void squadmc$legacyBars(GuiGraphics g, ResourceLocation texture, float x, float y, float z,
                                    float u, float v, float w, float h, float texW, float texH) {
        if (squadmc$creative()) RenderHelper.preciseBlit(g, texture, x, y, z, u, v, w, h, texW, texH);
    }

    @Inject(method = "renderSpeedInfo", at = @At("HEAD"), cancellable = true)
    private void squadmc$legacySpeed(GuiGraphics g, VehicleEntity vehicle, int width, int height,
                                     float partialTick, int offset, CallbackInfo ci) {
        if (!squadmc$creative()) ci.cancel();
    }
}
