package tech.squadmc.squadmcor.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.network.RepairProgressPacket;
import tech.squadmc.squadmcor.squadmc;

/**
 * РљРѕР»СЊС†Рѕ СЂРµРјРѕРЅС‚Р° РІРјРµСЃС‚Рѕ С‚РµРєСЃС‚Р° РЅР°Рґ С…РѕС‚Р±Р°СЂРѕРј: РёРєРѕРЅРєР° С‡РёРЅРёРјРѕР№ С‡Р°СЃС‚Рё Рё РґСѓРіР° РїРѕ С‡Р°СЃРѕРІРѕР№ РѕС‚ РІРµСЂС…Р°,
 * РєРѕС‚РѕСЂР°СЏ Р·Р°РїРѕР»РЅСЏРµС‚СЃСЏ РїРѕ РјРµСЂРµ СЂРµРјРѕРЅС‚Р°. Р‘РµР· С‚РµРєСЃС‚Р° Рё РїСЂРѕС†РµРЅС‚РѕРІ.
 * Р”Р°РЅРЅС‹Рµ РїСЂРёС…РѕРґСЏС‚ СЃ СЃРµСЂРІРµСЂР° (RepairProgressPacket); РµСЃР»Рё РїР°РєРµС‚С‹ РїРµСЂРµСЃС‚Р°Р»Рё РїСЂРёС…РѕРґРёС‚СЊ - РєРѕР»СЊС†Рѕ РіР°СЃРЅРµС‚.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public final class RepairHud {

    // ---- РЅР°СЃС‚СЂРѕР№РєРё ----
    /** Р Р°РґРёСѓСЃ Рё С‚РѕР»С‰РёРЅР° РєРѕР»СЊС†Р°. */
    private static final float RADIUS = 13F;
    private static final float THICKNESS = 2.5F;
    /** Р Р°Р·РјРµСЂ РёРєРѕРЅРєРё РІРЅСѓС‚СЂРё. */
    private static final int ICON_SIZE = 14;
    private static final int ICON_TEXTURE_SIZE = 32;
    /** Р¦РµРЅС‚СЂ РєРѕР»СЊС†Р° РѕС‚ РЅРёР·Р° СЌРєСЂР°РЅР°: РїРµС€РєРѕРј (С‚Р°Рј, РіРґРµ Р±С‹Р» С‚РµРєСЃС‚) Рё СЃРёРґСЏ РІ С‚РµС…РЅРёРєРµ (РЅР°Рґ РїР°РЅРµР»СЊСЋ РєРѕР»РµС†). */
    private static final float FROM_BOTTOM_ON_FOOT = 75F;
    private static final float FROM_BOTTOM_IN_VEHICLE = 120F;
    /** РЎРєРѕР»СЊРєРѕ РєРѕР»СЊС†Рѕ РІРёРґРЅРѕ РїРѕСЃР»Рµ РїРѕСЃР»РµРґРЅРµРіРѕ РѕР±РЅРѕРІР»РµРЅРёСЏ, РјСЃ (СЃС‚Р°РЅС†РёСЏ С€Р»С‘С‚ СЂР°Р· РІ СЃРµРєСѓРЅРґСѓ). */
    private static final long VISIBLE_MS = 1500L;
    private static final long FADE_MS = 300L;
    /** РќР°СЃРєРѕР»СЊРєРѕ Р±С‹СЃС‚СЂРѕ РґСѓРіР° РґРѕРіРѕРЅСЏРµС‚ РЅРѕРІРѕРµ Р·РЅР°С‡РµРЅРёРµ. */
    private static final float RESPONSE = 12F;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int TRACK_BG = 0x50FFFFFF;
    private static final int RED = 0xFFE02020;

    private static final String DIR = "textures/overlay/circles/";
    private static final ResourceLocation[] ICONS = {
            icon("hp"), icon("turret"), icon("track"), icon("wheel"), icon("engine_on"), icon("regen")};
    /** РРєРѕРЅРєР° СЂРµРіРµРЅР°: С‚РµРєСЃС‚СѓСЂР° 16x16, СЂРёСЃСѓРµС‚СЃСЏ 1 Рє 1, С‡С‚РѕР±С‹ РїР»СЋСЃ Р±С‹Р» С‡С‘С‚РєРёР№. */
    private static final int REGEN_SIZE = 16;

    private static RepairProgressPacket.Icon icon = RepairProgressPacket.Icon.HULL;
    private static float target;
    private static float shown;
    private static byte state;
    private static long lastUpdate;
    private static long lastFrame;

    private RepairHud() {
    }

    private static ResourceLocation icon(String name) {
        return new ResourceLocation(squadmc.MODID, DIR + name + ".png");
    }

    /** РР· РїР°РєРµС‚Р°, РІ РєР»РёРµРЅС‚СЃРєРѕРј РїРѕС‚РѕРєРµ. */
    public static void update(RepairProgressPacket.Icon newIcon, float progress, byte newState) {
        long now = System.currentTimeMillis();
        boolean fresh = now - lastUpdate > VISIBLE_MS || newIcon != icon;
        icon = newIcon;
        target = Mth.clamp(progress, 0F, 1F);
        if (fresh) shown = target;
        state = newState;
        lastUpdate = now;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        long now = System.currentTimeMillis();
        long age = now - lastUpdate;
        if (lastUpdate == 0L || age > VISIBLE_MS) return;

        float dt = Mth.clamp((now - lastFrame) / 1000F, 0F, 0.1F);
        lastFrame = now;
        shown += (target - shown) * (1F - (float) Math.exp(-dt * RESPONSE));
        float alpha = age < VISIBLE_MS - FADE_MS ? 1F : (VISIBLE_MS - age) / (float) FADE_MS;

        GuiGraphics g = event.getGuiGraphics();
        float cx = mc.getWindow().getGuiScaledWidth() / 2F;
        float cy = mc.getWindow().getGuiScaledHeight()
                - (mc.player.getVehicle() != null ? FROM_BOTTOM_IN_VEHICLE : FROM_BOTTOM_ON_FOOT);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        HudDraw.arc(g, cx, cy, RADIUS, RADIUS - THICKNESS, 0F, HudDraw.TWO_PI, HudDraw.fade(TRACK_BG, alpha));
        if (state == RepairProgressPacket.BLOCKED) {
            HudDraw.arc(g, cx, cy, RADIUS, RADIUS - THICKNESS, 0F, HudDraw.TWO_PI, HudDraw.fade(RED, alpha));
        } else {
            HudDraw.arc(g, cx, cy, RADIUS, RADIUS - THICKNESS, 0F, shown * HudDraw.TWO_PI, HudDraw.fade(WHITE, alpha));
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Иконка того же цвета, что и дуга (красная, когда ремонт заблокирован).
        int tint = state == RepairProgressPacket.BLOCKED ? RED : WHITE;
        RenderSystem.setShaderColor(((tint >> 16) & 0xFF) / 255F, ((tint >> 8) & 0xFF) / 255F, (tint & 0xFF) / 255F, alpha);
        boolean regen = icon == RepairProgressPacket.Icon.REGEN;
        int size = regen ? REGEN_SIZE : ICON_SIZE;
        int texture = regen ? REGEN_SIZE : ICON_TEXTURE_SIZE;
        int x = Math.round(cx - size / 2F);
        int y = Math.round(cy - size / 2F);
        g.blit(ICONS[icon.ordinal()], x, y, size, size, 0F, 0F, texture, texture, texture, texture);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }
}

