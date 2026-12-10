package tech.squadmc.squadmcor.client.hud;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import java.util.Locale;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.heli.HeliKeybinds;
import tech.squadmc.squadmcor.heli.client.EngineKeyHandler;
import tech.squadmc.squadmcor.heli.entity.vehicle.engine.EngineControl;
import tech.squadmc.squadmcor.repair.WheelLoss;
import tech.squadmc.squadmcor.squadmc;

/**
 * РќРёР¶РЅСЏСЏ РїР°РЅРµР»СЊ С‚РµС…РЅРёРєРё: СЂСЏРґ РёР· РјР°Р»РµРЅСЊРєРёС… РєРѕР»РµС† Рё СЃРїРёРґРѕРјРµС‚СЂР° РїРѕ С†РµРЅС‚СЂСѓ.
 *
 * <pre>
 *   [HP РєРѕСЂРїСѓСЃР°] [HP Р±Р°С€РЅРё]   (СЃРїРёРґРѕРјРµС‚СЂ)   [РґРІРёРіР°С‚РµР»СЊ] [С…РѕРґРѕРІР°СЏ]
 * </pre>
 *
 * Р’РѕРґРёС‚РµР»СЊ (РїРµСЂРІРѕРµ РјРµСЃС‚Рѕ) РІРёРґРёС‚ РІСЃС‘, С‡С‚Рѕ РµСЃС‚СЊ Сѓ РµРіРѕ С‚РµС…РЅРёРєРё: Сѓ РІРµСЂС‚РѕР»С‘С‚Р° РЅРµС‚ СЃРїРёРґРѕРјРµС‚СЂР° Рё С…РѕРґРѕРІРѕР№,
 * Сѓ С‚РµС…РЅРёРєРё Р±РµР· Р±Р°С€РЅРё РЅРµС‚ РєРѕР»СЊС†Р° Р±Р°С€РЅРё. РћСЃС‚Р°Р»СЊРЅС‹Рµ РјРµСЃС‚Р° РїР°РЅРµР»СЊ РЅРµ РІРёРґСЏС‚.
 * РџРѕРґР»РѕР¶РµРє Сѓ РєРѕР»РµС† РЅРµС‚: РёРєРѕРЅРєР° Рё РєРѕР»СЊС†Рѕ РІРѕРєСЂСѓРі РЅРµС‘.
 *
 * <ul>
 *   <li>Р—РґРѕСЂРѕРІСЊРµ РєРѕСЂРїСѓСЃР° Рё Р±Р°С€РЅРё: РґСѓРіР° РїРѕ С‡Р°СЃРѕРІРѕР№ РѕС‚ РІРµСЂС…Р°, РєРѕСЂРѕС‡Рµ СЃ РїРѕС‚РµСЂРµР№ HP, С†РІРµС‚ Р±РµР»С‹Р№ - Р¶С‘Р»С‚С‹Р№ (50%) - РєСЂР°СЃРЅС‹Р№.</li>
 *   <li>Р”РІРёРіР°С‚РµР»СЊ: РІС‹РєР»СЋС‡РµРЅ - СЃРµСЂРѕРµ РїРѕР»РЅРѕРµ РєРѕР»СЊС†Рѕ; Р·Р°РїСѓСЃРє - Р±РµР»Р°СЏ РґСѓРіР° СЂР°СЃС‚С‘С‚ РїРѕ С‡Р°СЃРѕРІРѕР№; СЂР°Р±РѕС‚Р°РµС‚ - Р±РµР»РѕРµ РїРѕР»РЅРѕРµ.</li>
 *   <li>РҐРѕРґРѕРІР°СЏ: Р»РµРІР°СЏ РїРѕР»РѕРІРёРЅР° РєРѕР»СЊС†Р° СЌС‚Рѕ Р»РµРІС‹Р№ Р±РѕСЂС‚, РїСЂР°РІР°СЏ - РїСЂР°РІС‹Р№; РїРѕР»РѕРІРёРЅР° СѓРєРѕСЂР°С‡РёРІР°РµС‚СЃСЏ СЃРЅРёР·Сѓ РІРІРµСЂС…
 *       РїРѕ РґРѕР»Рµ С†РµР»С‹С… РєРѕР»С‘СЃ, Сѓ РіСѓСЃРµРЅРёС†С‹ Р±РѕСЂС‚ Р»РёР±Рѕ С†РµР»С‹Р№, Р»РёР±Рѕ РїРѕР»РѕРІРёРЅС‹ РЅРµС‚.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public final class VehicleStatusCircles {

    // ---- РЅР°СЃС‚СЂРѕР№РєРё РІРЅРµС€РЅРµРіРѕ РІРёРґР° (РІСЃС‘ РІ РїРёРєСЃРµР»СЏС… GUI) ----
    /** Р’РЅРµС€РЅРёР№ СЂР°РґРёСѓСЃ РјР°Р»РµРЅСЊРєРѕРіРѕ РєРѕР»СЊС†Р°. */
    static final float RADIUS = 11F;
    /** РўРѕР»С‰РёРЅР° РєРѕР»СЊС†Р°. */
    static final float THICKNESS = 2F;
    /** РџСЂРѕСЃРІРµС‚ РјРµР¶РґСѓ СЃРѕСЃРµРґРЅРёРјРё РјР°Р»РµРЅСЊРєРёРјРё РєРѕР»СЊС†Р°РјРё. */
    private static final float GAP = 5F;
    /** РџСЂРѕСЃРІРµС‚ РјРµР¶РґСѓ СЃРїРёРґРѕРјРµС‚СЂРѕРј Рё Р±Р»РёР¶Р°Р№С€РёРјРё РєРѕР»СЊС†Р°РјРё. */
    private static final float DIAL_GAP = 8F;
    /** Р Р°СЃСЃС‚РѕСЏРЅРёРµ РѕС‚ РЅРёР·Р° СЌРєСЂР°РЅР° РґРѕ С†РµРЅС‚СЂР° СЃРїРёРґРѕРјРµС‚СЂР° Рё РєРѕР»РµС† (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ РЅР°Рґ С…РѕС‚Р±Р°СЂРѕРј). */
    private static final float CENTER_FROM_BOTTOM = 64F;
    /** РЈ РІРµСЂС‚РѕР»С‘С‚РѕРІ РєРѕР»СЊС†Р° СЃС‚РѕСЏС‚ РІ СЃР°РјРѕРј РЅРёР·Сѓ СЌРєСЂР°РЅР°: РѕС‚ РЅРёР·Р° РґРѕ С†РµРЅС‚СЂР° РєРѕР»СЊС†Р°. */
    private static final float HELI_CENTER_FROM_BOTTOM = RADIUS + 4F;
    /** Р Р°Р·РјРµСЂ РёРєРѕРЅРєРё РІРЅСѓС‚СЂРё РјР°Р»РµРЅСЊРєРѕРіРѕ РєРѕР»СЊС†Р°. */
    private static final int ICON_SIZE = 12;
    /** Р РµР°Р»СЊРЅС‹Р№ СЂР°Р·РјРµСЂ PNG РёРєРѕРЅРѕРє, РїРёРєСЃРµР»Рё. Р•СЃР»Рё РЅР°СЂРёСЃСѓРµС€СЊ РґСЂСѓРіРѕРіРѕ СЂР°Р·РјРµСЂР°, РїРѕРјРµРЅСЏР№ Р·РґРµСЃСЊ. */
    private static final int ICON_TEXTURE_SIZE = 32;
    /** РџРѕРєР°Р·С‹РІР°С‚СЊ РєРѕР»СЊС†Рѕ Р·РґРѕСЂРѕРІСЊСЏ РєРѕСЂРїСѓСЃР° РІСЃРµРј РјРµСЃС‚Р°Рј РІ С‚РµС…РЅРёРєРµ, Р° РЅРµ С‚РѕР»СЊРєРѕ РІРѕРґРёС‚РµР»СЋ (Р±Р°С€РЅСЏ Рё РѕСЃС‚Р°Р»СЊРЅРѕРµ С‚РѕР»СЊРєРѕ Сѓ РІРѕРґРёС‚РµР»СЏ). */
    private static final boolean HP_FOR_ALL_SEATS = false;

    /** РњР°СЃС€С‚Р°Р± РЅР°РґРїРёСЃРё СЃ РєР»Р°РІРёС€РµР№ РїРѕРґ РєРѕР»СЊС†РѕРј РґРІРёРіР°С‚РµР»СЏ. */
    private static final float HINT_SCALE = 0.85F;

    // ---- С†РІРµС‚Р° (ARGB) ----
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF707070;
    private static final int YELLOW = 0xFFFFD21F;
    private static final int RED = 0xFFE02020;

    private static final String DIR = "textures/overlay/circles/";
    private static final ResourceLocation ICON_HP = icon("hp");
    private static final ResourceLocation ICON_ENGINE_ON = icon("engine_on");
    private static final ResourceLocation ICON_ENGINE_OFF = icon("engine_off");
    private static final ResourceLocation ICON_TRACK = icon("track");
    private static final ResourceLocation ICON_WHEEL = icon("wheel");
    private static final ResourceLocation ICON_TURRET = icon("turret");

    private static final float TWO_PI = HudDraw.TWO_PI;

    private VehicleStatusCircles() {
    }

    private static ResourceLocation icon(String name) {
        return new ResourceLocation(squadmc.MODID, DIR + name + ".png");
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) {
            SpeedometerHud.reset();
            return;
        }
        if (!(player.getVehicle() instanceof VehicleEntity vehicle)) {
            SpeedometerHud.reset();
            return;
        }

        boolean driver = vehicle.getFirstPassenger() == player;
        boolean hasTurret = vehicle.hasTurret() && vehicle.getTurretMaxHealth() > 0F;
        boolean showHealth = driver || HP_FOR_ALL_SEATS;
        if (!showHealth) {
            SpeedometerHud.reset();
            return;
        }

        EngineType type = vehicle.computed().getEngineType();
        boolean ground = type == EngineType.TRACK || type == EngineType.WHEEL;
        boolean showDial = driver && ground;
        boolean heli = type == EngineType.HELICOPTER;
        // РЈ РІРµСЂС‚РѕР»С‘С‚РѕРІ РєРѕР»СЊС†Р° Р±Р°С€РЅРё РЅРµС‚: РІС‹Р±РёС‚СЊ Р±Р°С€РЅСЋ РІРµСЂС‚РѕР»С‘С‚Сѓ РЅРµР»СЊР·СЏ.
        boolean showTurret = driver && hasTurret && !heli;
        boolean showEngine = driver && EngineControl.appliesTo(vehicle);
        boolean showGear = driver && ground;
        if (!showDial) SpeedometerHud.reset();

        GuiGraphics g = event.getGuiGraphics();
        float partial = event.getPartialTick();
        float cx = mc.getWindow().getGuiScaledWidth() / 2F;
        float cy = mc.getWindow().getGuiScaledHeight() - (heli ? HELI_CENTER_FROM_BOTTOM : CENTER_FROM_BOTTOM);
        float pitch = RADIUS * 2F + GAP;
        // РћС‚ С†РµРЅС‚СЂР° РґРѕ Р±Р»РёР¶Р°Р№С€РµРіРѕ РєРѕР»СЊС†Р°: СЃРїРёРґРѕРјРµС‚СЂ СЃ РїСЂРѕСЃРІРµС‚РѕРј, Р° Р±РµР· СЃРїРёРґРѕРјРµС‚СЂР° РїРѕР»РѕРІРёРЅР° РѕР±С‹С‡РЅРѕРіРѕ РїСЂРѕСЃРІРµС‚Р°.
        float inner = (showDial ? SpeedometerHud.RADIUS + DIAL_GAP : GAP / 2F) + RADIUS;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // РЎР»РµРІР° РЅР°РїСЂР°РІРѕ: [HP РєРѕСЂРїСѓСЃР°] [HP Р±Р°С€РЅРё] (СЃРїРёРґРѕРјРµС‚СЂ). Р‘Р»РёР¶Рµ РІСЃРµРіРѕ Рє С†РµРЅС‚СЂСѓ СЃС‚РѕРёС‚ Р±Р°С€РЅСЏ, РµСЃР»Рё РѕРЅР° РµСЃС‚СЊ.
        float x = cx - inner;
        if (showTurret) {
            drawTurret(g, vehicle, x, cy);
            x -= pitch;
        }
        if (showHealth) drawHealth(g, vehicle, x, cy);

        // РЎРїСЂР°РІР°: (СЃРїРёРґРѕРјРµС‚СЂ) [РґРІРёРіР°С‚РµР»СЊ] [С…РѕРґРѕРІР°СЏ].
        x = cx + inner;
        float engineX = x;
        if (showEngine) {
            drawEngine(g, vehicle, x, cy, partial);
            x += pitch;
        }
        if (showGear) drawRunningGear(g, vehicle, type == EngineType.TRACK, x, cy);

        if (showDial) {
            float max = type == EngineType.TRACK ? SpeedometerHud.MAX_TRACKED_KMH : SpeedometerHud.MAX_WHEELED_KMH;
            SpeedometerHud.draw(g, mc.font, vehicle, cx, cy, max);
        }

        // РџРѕРґСЃРєР°Р·РєР° СЃ РєР»Р°РІРёС€РµР№ СЂРёСЃСѓРµС‚СЃСЏ РїРѕСЃР»РµРґРЅРµР№. РўРµРєСЃС‚ Minecraft РїРѕСЃР»Рµ СЃРµР±СЏ РІС‹РєР»СЋС‡Р°РµС‚ СЃРјРµС€РёРІР°РЅРёРµ (blend),
        // Рё РµСЃР»Рё СЂРёСЃРѕРІР°С‚СЊ РµРіРѕ СЂР°РЅСЊС€Рµ, РІСЃС‘ С‡С‚Рѕ РїРѕСЃР»Рµ РЅРµРіРѕ (РёРєРѕРЅРєР° С…РѕРґРѕРІРѕР№, С†РёС„РµСЂР±Р»Р°С‚ СЃРїРёРґРѕРјРµС‚СЂР°) С‚РµСЂСЏР»Рѕ
        // РїСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ: С†РёС„РµСЂР±Р»Р°С‚ СЃС‚Р°РЅРѕРІРёР»СЃСЏ С‡С‘СЂРЅС‹Рј СЃ СЏСЂРєРѕР№ Р±РµР»РѕР№ РѕР±РІРѕРґРєРѕР№, Р° Сѓ РёРєРѕРЅРєРё РІС‹Р»РµР·Р°Р»Рё
        // РЅРµРІРёРґРёРјС‹Рµ РїРёРєСЃРµР»Рё PNG, Р±СѓРґС‚Рѕ РґРІРµ РёРєРѕРЅРєРё РЅР°Р»РѕР¶РµРЅС‹ РґСЂСѓРі РЅР° РґСЂСѓРіР°. РР·-Р·Р° СЌС‚РѕРіРѕ РїСЂРё РІС‹РєР»СЋС‡РµРЅРЅРѕРј
        // РґРІРёРіР°С‚РµР»Рµ (РєРѕРіРґР° РїРѕРґСЃРєР°Р·РєР° РІРёРґРЅР°) РїР°РЅРµР»СЊ РІС‹РіР»СЏРґРµР»Р° РёРЅР°С‡Рµ, С‡РµРј РїСЂРё СЂР°Р±РѕС‚Р°СЋС‰РµРј.
        if (showEngine && EngineControl.state(vehicle) != EngineControl.RUNNING) {
            // РЈ РІРµСЂС‚РѕР»С‘С‚Р° РєРѕР»СЊС†Р° Сѓ СЃР°РјРѕРіРѕ РєСЂР°СЏ СЌРєСЂР°РЅР°, РїРѕСЌС‚РѕРјСѓ РїРѕРґСЃРєР°Р·РєР° РЅР°Рґ РєРѕР»СЊС†РѕРј, Р° РЅРµ РїРѕРґ РЅРёРј.
            float hintY = heli ? cy - RADIUS - 3F - mc.font.lineHeight * HINT_SCALE : cy + RADIUS + 3F;
            keyHint(g, engineX, hintY);
        }

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------ Р·РґРѕСЂРѕРІСЊРµ

    private static void drawHealth(GuiGraphics g, VehicleEntity vehicle, float cx, float cy) {
        float max = vehicle.getMaxHealth();
        float fraction = max <= 0F ? 0F : Mth.clamp(vehicle.getHealth() / max, 0F, 1F);
        if (vehicle.isWreck()) fraction = 0F;
        arc(g, cx, cy, 0F, fraction * TWO_PI, healthColor(fraction));
        icon(g, ICON_HP, cx, cy, healthColor(fraction));
    }

    /** 100% Р±РµР»С‹Р№, 50% Р¶С‘Р»С‚С‹Р№, 0% РєСЂР°СЃРЅС‹Р№, РјРµР¶РґСѓ РЅРёРјРё РїР»Р°РІРЅРѕ. */
    private static int healthColor(float fraction) {
        if (fraction >= 0.5F) return mix(YELLOW, WHITE, (fraction - 0.5F) * 2F);
        return mix(RED, YELLOW, fraction * 2F);
    }

    // ------------------------------------------------------------------ Р±Р°С€РЅСЏ

    /** РљРѕР»СЊС†Рѕ С†РµР»РѕСЃС‚РЅРѕСЃС‚Рё Р±Р°С€РЅРё: С‚РѕС‚ Р¶Рµ С†РІРµС‚, С‡С‚Рѕ Сѓ Р·РґРѕСЂРѕРІСЊСЏ (Р±РµР»С‹Р№ - Р¶С‘Р»С‚С‹Р№ - РєСЂР°СЃРЅС‹Р№). */
    private static void drawTurret(GuiGraphics g, VehicleEntity vehicle, float cx, float cy) {
        float max = vehicle.getTurretMaxHealth();
        float fraction = max <= 0F ? 0F : Mth.clamp(vehicle.getTurretHealth() / max, 0F, 1F);
        if (vehicle.getTurretDamaged()) fraction = 0F;
        arc(g, cx, cy, 0F, fraction * TWO_PI, healthColor(fraction));
        icon(g, ICON_TURRET, cx, cy, healthColor(fraction));
    }

    // ------------------------------------------------------------------ РґРІРёРіР°С‚РµР»СЊ

    private static void drawEngine(GuiGraphics g, VehicleEntity vehicle, float cx, float cy, float partial) {
        byte state = EngineControl.state(vehicle);
        if (state == EngineControl.RUNNING) {
            arc(g, cx, cy, 0F, TWO_PI, WHITE);
            icon(g, ICON_ENGINE_ON, cx, cy, WHITE);
            return;
        }
        // Р’С‹РєР»СЋС‡РµРЅ РёР»Рё Р·Р°РїСѓСЃРєР°РµС‚СЃСЏ: СЃРµСЂРѕРµ РїРѕР»РЅРѕРµ РєРѕР»СЊС†Рѕ, РїРѕРІРµСЂС… РЅРµРіРѕ Р±РµР»Р°СЏ РґСѓРіР° РїСЂРѕРіСЂРµСЃСЃР° Р·Р°РїСѓСЃРєР°.
        arc(g, cx, cy, 0F, TWO_PI, GRAY);
        if (state == EngineControl.STARTING) {
            arc(g, cx, cy, 0F, EngineKeyHandler.startProgress(vehicle, partial) * TWO_PI, WHITE);
        }
        icon(g, ICON_ENGINE_OFF, cx, cy, WHITE);
        // РџРѕРєР° РґРІРёРіР°С‚РµР»СЊ РЅРµ Р·Р°РїСѓС‰РµРЅ РїРѕР»РЅРѕСЃС‚СЊСЋ, РїРѕРґ РєРѕР»СЊС†РѕРј РЅР°РїРёСЃР°РЅР° РєР»Р°РІРёС€Р° Р·Р°РїСѓСЃРєР° (РІСЃРµРіРґР° Р»Р°С‚РёРЅРёС†РµР№).
        // РЎР°РјР° РїРѕРґСЃРєР°Р·РєР° СЂРёСЃСѓРµС‚СЃСЏ РІ РєРѕРЅС†Рµ onRenderGui, СЃРј. РєРѕРјРјРµРЅС‚Р°СЂРёР№ С‚Р°Рј.
    }

    /** РќР°Р·РІР°РЅРёРµ РєР»Р°РІРёС€Рё Р·Р°РїСѓСЃРєР° РґРІРёРіР°С‚РµР»СЏ РїРѕ-Р°РЅРіР»РёР№СЃРєРё, РЅРµР·Р°РІРёСЃРёРјРѕ РѕС‚ СЏР·С‹РєР° РёРіСЂС‹: R, LEFT SHIFT, MOUSE 4. */
    private static String keyLabel() {
        String name = HeliKeybinds.ENGINE_START.getKey().getName(); // РЅР°РїСЂРёРјРµСЂ key.keyboard.r
        if (name.startsWith("key.keyboard.")) name = name.substring("key.keyboard.".length());
        else if (name.startsWith("key.mouse.")) name = "mouse " + name.substring("key.mouse.".length());
        else if (name.startsWith("key.")) name = name.substring("key.".length());
        return name.replace('.', ' ').replace('_', ' ').toUpperCase(Locale.ROOT);
    }

    private static void keyHint(GuiGraphics g, float cx, float y) {
        var font = Minecraft.getInstance().font;
        String label = keyLabel();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, y, 0F);
        pose.scale(HINT_SCALE, HINT_SCALE, 1F);
        g.drawString(font, label, -font.width(label) / 2, 0, WHITE, true);
        pose.popPose();
    }

    // ------------------------------------------------------------------ С…РѕРґРѕРІР°СЏ

    private static void drawRunningGear(GuiGraphics g, VehicleEntity vehicle, boolean tracked, float cx, float cy) {
        float left = sideAlive(vehicle, tracked, true);
        float right = sideAlive(vehicle, tracked, false);
        // РџСЂР°РІР°СЏ РїРѕР»РѕРІРёРЅР°: РѕС‚ РІРµСЂС…Р° РїРѕ С‡Р°СЃРѕРІРѕР№ РІРЅРёР·. Р›РµРІР°СЏ: РѕС‚ РІРµСЂС…Р° РїСЂРѕС‚РёРІ С‡Р°СЃРѕРІРѕР№ РІРЅРёР·.
        // РћР±Рµ СѓРєРѕСЂР°С‡РёРІР°СЋС‚СЃСЏ СЃРЅРёР·Сѓ, С‚Рѕ РµСЃС‚СЊ РѕСЃС‚Р°СЋС‚СЃСЏ С‡Р°СЃС‚Рё, Р±Р»РёР¶РЅРёРµ Рє РІРµСЂС…Сѓ.
        // Цвет каждой половины и иконки - по здоровью ходовой (белый - жёлтый - красный), как у HP.
        arc(g, cx, cy, 0F, right * TWO_PI / 2F, healthColor(right));
        arc(g, cx, cy, TWO_PI - left * TWO_PI / 2F, left * TWO_PI / 2F, healthColor(left));
        icon(g, tracked ? ICON_TRACK : ICON_WHEEL, cx, cy, healthColor((left + right) / 2F));
    }

    /** Р”РѕР»СЏ С†РµР»РѕР№ С…РѕРґРѕРІРѕР№ Р±РѕСЂС‚Р°: 0..1. */
    private static float sideAlive(VehicleEntity vehicle, boolean tracked, boolean left) {
        if (!tracked && WheelLoss.applies(vehicle)) {
            int total = WheelLoss.wheelsOnSide(vehicle, left);
            int lost = WheelLoss.lost(vehicle, left);
            return Mth.clamp((total - lost) / (float) total, 0F, 1F);
        }
        boolean damaged = left ? vehicle.getLeftWheelDamaged() : vehicle.getRightWheelDamaged();
        return damaged ? 0F : 1F;
    }

    // ------------------------------------------------------------------ СЂРёСЃРѕРІР°РЅРёРµ

    private static void icon(GuiGraphics g, ResourceLocation texture, float cx, float cy, int argb) {
        // РРєРѕРЅРєРё РІСЃРµРіРґР° СЂРёСЃСѓСЋС‚СЃСЏ СЃ РїСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊСЋ, С‡С‚Рѕ Р±С‹ РЅРё РЅР°СЂРёСЃРѕРІР°Р»Рё РїРµСЂРµРґ РЅРёРјРё.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Иконка красится в цвет своей дуги.
        RenderSystem.setShaderColor(((argb >> 16) & 0xFF) / 255F, ((argb >> 8) & 0xFF) / 255F, (argb & 0xFF) / 255F, 1F);
        int x = Math.round(cx - ICON_SIZE / 2F);
        int y = Math.round(cy - ICON_SIZE / 2F);
        g.blit(texture, x, y, ICON_SIZE, ICON_SIZE, 0F, 0F,
                ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    private static void arc(GuiGraphics g, float cx, float cy, float from, float sweep, int argb) {
        HudDraw.arc(g, cx, cy, RADIUS, RADIUS - THICKNESS, from, sweep, argb);
    }

    private static int mix(int from, int to, float t) {
        return HudDraw.mix(from, to, t);
    }
}

