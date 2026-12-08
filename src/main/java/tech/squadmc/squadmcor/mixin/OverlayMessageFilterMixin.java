package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Подсказки над хотбаром у едущего в технике: в выживании не показываем процент запуска двигателя
 * и сообщение про нехватку патронов. В креативе всё остаётся.
 */
@Mixin(Gui.class)
public abstract class OverlayMessageFilterMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final Logger SQUADMC$LOG = LogUtils.getLogger();
    @org.spongepowered.asm.mixin.Unique
    private static final Set<String> SQUADMC$SEEN = new HashSet<>();

    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void squadmc$filterVehicleMessages(Component message, boolean animate, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isCreative() || !(player.getVehicle() instanceof VehicleEntity)) return;
        if (!(message.getContents() instanceof TranslatableContents translatable)) return;

        String key = translatable.getKey();
        boolean block = key.equals("message.squadmc.heli_engine_starting") || squadmc$isAmmoMessage(key);
        // Каждый ключ пишем в latest.log один раз: так видно, как называется сообщение, если фильтр его не поймал.
        if (SQUADMC$SEEN.add(key)) {
            SQUADMC$LOG.info("[SquadMC] vehicle overlay message key={} blocked={}", key, block);
        }
        if (block) ci.cancel();
    }

    @org.spongepowered.asm.mixin.Unique
    private static boolean squadmc$isAmmoMessage(String key) {
        String k = key.toLowerCase(Locale.ROOT);
        // "switch_ammo" (смена типа боеприпаса) нужен игроку, остальные сообщения про патроны скрываем.
        return k.contains("ammo") && !k.contains("switch");
    }
}
