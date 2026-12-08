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
 * Кольцо ремонта вместо текста над хотбаром: иконка чинимой части и дуга по часовой от верха,
 * которая заполняется по мере ремонта. Без текста и процентов.
 * Данные приходят с сервера (RepairProgressPacket); если пакеты перестали приходить - кольцо гаснет.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public final class RepairHud {

    // ---- настройки ----
    /** Радиус и толщина кольца. */
    private static final float RADIUS = 13F;
    private static final float THICKNESS = 2.5F;
    /** Размер иконки внутри. */
    private static final int ICON_SIZE = 14;
    private static final int ICON_TEXTURE_SIZE = 32;
    /** Центр кольца от низа экрана: пешком (там, где был текст) и сидя в технике (над панелью колец). */
    private static final float FROM_BOTTOM_ON_FOOT = 75F;
    private static final float FROM_BOTTOM_IN_VEHICLE = 120F;
    /** Сколько кольцо видно после последнего обновления, мс (станция шлёт раз в секунду). */
    private static final long VISIBLE_MS = 1500L;
    private static final long FADE_MS = 300L;
    /** Насколько быстро дуга догоняет новое значение. */
    private static final float RESPONSE = 12F;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int TRACK_BG = 0x50FFFFFF;
    private static final int RED = 0xFFE02020;

    private static final String DIR = "textures/overlay/circles/";
    private static final ResourceLocation[] ICONS = {
            icon("hp"), icon("turret"), icon("track"), icon("wheel"), icon("engine_on"), icon("regen")};
    /** Иконка регена: текстура 16x16, рисуется 1 к 1, чтобы плюс был чёткий. */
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

    /** Из пакета, в клиентском потоке. */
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
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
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
