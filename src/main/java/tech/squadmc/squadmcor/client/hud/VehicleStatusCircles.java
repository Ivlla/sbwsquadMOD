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
 * Нижняя панель техники: ряд из маленьких колец и спидометра по центру.
 *
 * <pre>
 *   [HP корпуса] [HP башни]   (спидометр)   [двигатель] [ходовая]
 * </pre>
 *
 * Водитель (первое место) видит всё, что есть у его техники: у вертолёта нет спидометра и ходовой,
 * у техники без башни нет кольца башни. Остальные места панель не видят.
 * Подложек у колец нет: иконка и кольцо вокруг неё.
 *
 * <ul>
 *   <li>Здоровье корпуса и башни: дуга по часовой от верха, короче с потерей HP, цвет белый - жёлтый (50%) - красный.</li>
 *   <li>Двигатель: выключен - серое полное кольцо; запуск - белая дуга растёт по часовой; работает - белое полное.</li>
 *   <li>Ходовая: левая половина кольца это левый борт, правая - правый; половина укорачивается снизу вверх
 *       по доле целых колёс, у гусеницы борт либо целый, либо половины нет.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public final class VehicleStatusCircles {

    // ---- настройки внешнего вида (всё в пикселях GUI) ----
    /** Внешний радиус маленького кольца. */
    static final float RADIUS = 11F;
    /** Толщина кольца. */
    static final float THICKNESS = 2F;
    /** Просвет между соседними маленькими кольцами. */
    private static final float GAP = 5F;
    /** Просвет между спидометром и ближайшими кольцами. */
    private static final float DIAL_GAP = 8F;
    /** Расстояние от низа экрана до центра спидометра и колец (по умолчанию над хотбаром). */
    private static final float CENTER_FROM_BOTTOM = 64F;
    /** У вертолётов кольца стоят в самом низу экрана: от низа до центра кольца. */
    private static final float HELI_CENTER_FROM_BOTTOM = RADIUS + 4F;
    /** Размер иконки внутри маленького кольца. */
    private static final int ICON_SIZE = 12;
    /** Реальный размер PNG иконок, пиксели. Если нарисуешь другого размера, поменяй здесь. */
    private static final int ICON_TEXTURE_SIZE = 32;
    /** Показывать кольцо здоровья корпуса всем местам в технике, а не только водителю (башня и остальное только у водителя). */
    private static final boolean HP_FOR_ALL_SEATS = false;

    /** Масштаб надписи с клавишей под кольцом двигателя. */
    private static final float HINT_SCALE = 0.85F;

    // ---- цвета (ARGB) ----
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
        // У вертолётов кольца башни нет: выбить башню вертолёту нельзя.
        boolean showTurret = driver && hasTurret && !heli;
        boolean showEngine = driver && EngineControl.appliesTo(vehicle);
        boolean showGear = driver && ground;
        if (!showDial) SpeedometerHud.reset();

        GuiGraphics g = event.getGuiGraphics();
        float partial = event.getPartialTick();
        float cx = mc.getWindow().getGuiScaledWidth() / 2F;
        float cy = mc.getWindow().getGuiScaledHeight() - (heli ? HELI_CENTER_FROM_BOTTOM : CENTER_FROM_BOTTOM);
        float pitch = RADIUS * 2F + GAP;
        // От центра до ближайшего кольца: спидометр с просветом, а без спидометра половина обычного просвета.
        float inner = (showDial ? SpeedometerHud.RADIUS + DIAL_GAP : GAP / 2F) + RADIUS;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // Слева направо: [HP корпуса] [HP башни] (спидометр). Ближе всего к центру стоит башня, если она есть.
        float x = cx - inner;
        if (showTurret) {
            drawTurret(g, vehicle, x, cy);
            x -= pitch;
        }
        if (showHealth) drawHealth(g, vehicle, x, cy);

        // Справа: (спидометр) [двигатель] [ходовая].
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

        // Подсказка с клавишей рисуется последней. Текст Minecraft после себя выключает смешивание (blend),
        // и если рисовать его раньше, всё что после него (иконка ходовой, циферблат спидометра) теряло
        // прозрачность: циферблат становился чёрным с яркой белой обводкой, а у иконки вылезали
        // невидимые пиксели PNG, будто две иконки наложены друг на друга. Из-за этого при выключенном
        // двигателе (когда подсказка видна) панель выглядела иначе, чем при работающем.
        if (showEngine && EngineControl.state(vehicle) != EngineControl.RUNNING) {
            // У вертолёта кольца у самого края экрана, поэтому подсказка над кольцом, а не под ним.
            float hintY = heli ? cy - RADIUS - 3F - mc.font.lineHeight * HINT_SCALE : cy + RADIUS + 3F;
            keyHint(g, engineX, hintY);
        }

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------ здоровье

    private static void drawHealth(GuiGraphics g, VehicleEntity vehicle, float cx, float cy) {
        float max = vehicle.getMaxHealth();
        float fraction = max <= 0F ? 0F : Mth.clamp(vehicle.getHealth() / max, 0F, 1F);
        if (vehicle.isWreck()) fraction = 0F;
        arc(g, cx, cy, 0F, fraction * TWO_PI, healthColor(fraction));
        icon(g, ICON_HP, cx, cy);
    }

    /** 100% белый, 50% жёлтый, 0% красный, между ними плавно. */
    private static int healthColor(float fraction) {
        if (fraction >= 0.5F) return mix(YELLOW, WHITE, (fraction - 0.5F) * 2F);
        return mix(RED, YELLOW, fraction * 2F);
    }

    // ------------------------------------------------------------------ башня

    /** Кольцо целостности башни: тот же цвет, что у здоровья (белый - жёлтый - красный). */
    private static void drawTurret(GuiGraphics g, VehicleEntity vehicle, float cx, float cy) {
        float max = vehicle.getTurretMaxHealth();
        float fraction = max <= 0F ? 0F : Mth.clamp(vehicle.getTurretHealth() / max, 0F, 1F);
        if (vehicle.getTurretDamaged()) fraction = 0F;
        arc(g, cx, cy, 0F, fraction * TWO_PI, healthColor(fraction));
        icon(g, ICON_TURRET, cx, cy);
    }

    // ------------------------------------------------------------------ двигатель

    private static void drawEngine(GuiGraphics g, VehicleEntity vehicle, float cx, float cy, float partial) {
        byte state = EngineControl.state(vehicle);
        if (state == EngineControl.RUNNING) {
            arc(g, cx, cy, 0F, TWO_PI, WHITE);
            icon(g, ICON_ENGINE_ON, cx, cy);
            return;
        }
        // Выключен или запускается: серое полное кольцо, поверх него белая дуга прогресса запуска.
        arc(g, cx, cy, 0F, TWO_PI, GRAY);
        if (state == EngineControl.STARTING) {
            arc(g, cx, cy, 0F, EngineKeyHandler.startProgress(vehicle, partial) * TWO_PI, WHITE);
        }
        icon(g, ICON_ENGINE_OFF, cx, cy);
        // Пока двигатель не запущен полностью, под кольцом написана клавиша запуска (всегда латиницей).
        // Сама подсказка рисуется в конце onRenderGui, см. комментарий там.
    }

    /** Название клавиши запуска двигателя по-английски, независимо от языка игры: R, LEFT SHIFT, MOUSE 4. */
    private static String keyLabel() {
        String name = HeliKeybinds.ENGINE_START.getKey().getName(); // например key.keyboard.r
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

    // ------------------------------------------------------------------ ходовая

    private static void drawRunningGear(GuiGraphics g, VehicleEntity vehicle, boolean tracked, float cx, float cy) {
        float left = sideAlive(vehicle, tracked, true);
        float right = sideAlive(vehicle, tracked, false);
        // Правая половина: от верха по часовой вниз. Левая: от верха против часовой вниз.
        // Обе укорачиваются снизу, то есть остаются части, ближние к верху.
        arc(g, cx, cy, 0F, right * TWO_PI / 2F, WHITE);
        arc(g, cx, cy, TWO_PI - left * TWO_PI / 2F, left * TWO_PI / 2F, WHITE);
        icon(g, tracked ? ICON_TRACK : ICON_WHEEL, cx, cy);
    }

    /** Доля целой ходовой борта: 0..1. */
    private static float sideAlive(VehicleEntity vehicle, boolean tracked, boolean left) {
        if (!tracked && WheelLoss.applies(vehicle)) {
            int total = WheelLoss.wheelsOnSide(vehicle, left);
            int lost = WheelLoss.lost(vehicle, left);
            return Mth.clamp((total - lost) / (float) total, 0F, 1F);
        }
        boolean damaged = left ? vehicle.getLeftWheelDamaged() : vehicle.getRightWheelDamaged();
        return damaged ? 0F : 1F;
    }

    // ------------------------------------------------------------------ рисование

    private static void icon(GuiGraphics g, ResourceLocation texture, float cx, float cy) {
        // Иконки всегда рисуются с прозрачностью, что бы ни нарисовали перед ними.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        int x = Math.round(cx - ICON_SIZE / 2F);
        int y = Math.round(cy - ICON_SIZE / 2F);
        g.blit(texture, x, y, ICON_SIZE, ICON_SIZE, 0F, 0F,
                ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE);
    }

    private static void arc(GuiGraphics g, float cx, float cy, float from, float sweep, int argb) {
        HudDraw.arc(g, cx, cy, RADIUS, RADIUS - THICKNESS, from, sweep, argb);
    }

    private static int mix(int from, int to, float t) {
        return HudDraw.mix(from, to, t);
    }
}
