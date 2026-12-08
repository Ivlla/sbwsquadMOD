package tech.squadmc.squadmcor.client.hud;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Круглый спидометр водителя наземной техники: тёмный циферблат на 270 градусов, цифры вдоль шкалы,
 * стрелка с хвостом и ступица с буквой N/D/R (стоит / едет вперёд / едет назад).
 * Числом скорость нигде не пишется, игрок читает её по стрелке. Рисуется из VehicleStatusCircles.
 */
final class SpeedometerHud {

    // ---- настройки ----
    /** Верх шкалы, км/ч. Подписей девять: 0, max/8, ... max. */
    static final float MAX_TRACKED_KMH = 80F;
    static final float MAX_WHEELED_KMH = 160F;
    /** Радиус циферблата. */
    static final float RADIUS = 36F;
    /** Масштаб цифр (1 = обычный шрифт Minecraft). */
    private static final float LABEL_SCALE = 0.55F;
    /** Максимальный наклон цифр вдоль шкалы, градусы (чтобы внизу не были вверх ногами). */
    private static final float LABEL_MAX_TILT_DEG = 70F;
    /** Малых делений между подписанными. */
    private static final int MINOR_PER_MAJOR = 5;
    /** Насколько быстро стрелка догоняет скорость (больше = резче). */
    private static final float NEEDLE_RESPONSE = 9F;
    /** Скорость, ниже которой буква в центре N, км/ч. */
    private static final float NEUTRAL_BELOW_KMH = 1F;

    private static final int MAJORS = 8;
    /** Шкала занимает 270 градусов: от нижнего левого до нижнего правого края. */
    private static final float SWEEP = (float) Math.toRadians(270.0);
    private static final float START = -SWEEP / 2F;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int FACE = 0xA0101010;

    private static float shown;
    private static long lastNanos;

    private SpeedometerHud() {
    }

    /** Вызывается, когда спидометр не рисуется: следующий показ начнётся без разгона стрелки. */
    static void reset() {
        lastNanos = 0L;
    }

    static void draw(GuiGraphics g, Font font, VehicleEntity vehicle, float cx, float cy, float max) {
        float kmh = (float) (vehicle.getAbsoluteSpeed() * 72.0);
        long now = System.nanoTime();
        if (lastNanos == 0L) {
            shown = kmh;
        } else {
            float dt = Mth.clamp((now - lastNanos) / 1.0E9F, 0F, 0.1F);
            shown += (kmh - shown) * (1F - (float) Math.exp(-dt * NEEDLE_RESPONSE));
        }
        lastNanos = now;

        drawFace(g, cx, cy);
        drawScale(g, font, cx, cy, max);
        drawNeedle(g, font, cx, cy, Mth.clamp(shown / max, 0F, 1F), gearLetter(vehicle, kmh));
    }

    /** Угол по часовой от верха: начало шкалы внизу слева, середина вверху, конец внизу справа. */
    private static float angle(float fraction) {
        return START + fraction * SWEEP;
    }

    private static void drawFace(GuiGraphics g, float cx, float cy) {
        HudDraw.disc(g, cx, cy, RADIUS, FACE);
        HudDraw.arc(g, cx, cy, RADIUS, RADIUS - 1F, 0F, HudDraw.TWO_PI, HudDraw.fade(WHITE, 0.45F));
    }

    private static void drawScale(GuiGraphics g, Font font, float cx, float cy, float max) {
        int total = MAJORS * MINOR_PER_MAJOR;
        for (int i = 0; i <= total; i++) {
            boolean major = i % MINOR_PER_MAJOR == 0;
            float a = angle(i / (float) total);
            float len = major ? 4.5F : 2.2F;
            float outer = RADIUS - 2.5F;
            float s = Mth.sin(a);
            float c = Mth.cos(a);
            HudDraw.line(g, cx + s * outer, cy - c * outer, cx + s * (outer - len), cy - c * (outer - len),
                    major ? 1.2F : 0.7F, HudDraw.fade(WHITE, major ? 0.95F : 0.55F));
        }
        for (int i = 0; i <= MAJORS; i++) {
            float a = angle(i / (float) MAJORS);
            float r = RADIUS - 12.5F;
            float tilt = (float) Math.toRadians(Mth.clamp((float) Math.toDegrees(a), -LABEL_MAX_TILT_DEG, LABEL_MAX_TILT_DEG));
            drawLabel(g, font, String.valueOf(Math.round(max * i / MAJORS)),
                    cx + Mth.sin(a) * r, cy - Mth.cos(a) * r, tilt);
        }
    }

    private static void drawLabel(GuiGraphics g, Font font, String text, float x, float y, float tilt) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0F);
        pose.mulPose(Axis.ZP.rotation(tilt));
        pose.scale(LABEL_SCALE, LABEL_SCALE, 1F);
        g.drawString(font, text, -font.width(text) / 2, -font.lineHeight / 2, WHITE, false);
        pose.popPose();
    }

    private static void drawNeedle(GuiGraphics g, Font font, float cx, float cy, float fraction, String letter) {
        float a = angle(fraction);
        float s = Mth.sin(a);
        float c = Mth.cos(a);
        float tip = RADIUS - 5F;
        float tail = 6F;
        HudDraw.line(g, cx - s * tail, cy + c * tail, cx + s * tip, cy - c * tip, 1.6F, WHITE);

        // ступица с буквой
        HudDraw.disc(g, cx, cy, 6F, 0xFF101010);
        HudDraw.arc(g, cx, cy, 6F, 5.2F, 0F, HudDraw.TWO_PI, WHITE);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0F);
        pose.scale(0.7F, 0.7F, 1F);
        g.drawString(font, letter, -font.width(letter) / 2, -font.lineHeight / 2 + 1, WHITE, false);
        pose.popPose();
    }

    /** N - стоит, D - едет вперёд, R - едет назад (у техники SBW передач нет, считаем по направлению скорости). */
    private static String gearLetter(VehicleEntity vehicle, float kmh) {
        if (kmh < NEUTRAL_BELOW_KMH) return "N";
        float yaw = vehicle.getYRot() * Mth.DEG_TO_RAD;
        Vec3 motion = vehicle.getDeltaMovement();
        double along = motion.x * -Mth.sin(yaw) + motion.z * Mth.cos(yaw);
        return along >= 0.0 ? "D" : "R";
    }
}
