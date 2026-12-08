package tech.squadmc.squadmcor.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Простые заливные фигуры для HUD: дуга кольца, линия, диск. Цвета ARGB. */
final class HudDraw {
    static final float TWO_PI = (float) (Math.PI * 2.0);

    private HudDraw() {
    }

    /**
     * Дуга кольца. Угол считается по часовой стрелке от верха: 0 - верх, PI/2 - право, PI - низ.
     * inner = 0 даёт сектор (диск, если sweep = 2*PI).
     */
    static void arc(GuiGraphics g, float cx, float cy, float outer, float inner, float from, float sweep, int argb) {
        if (sweep <= 0.001F) return;
        sweep = Math.min(sweep, TWO_PI);
        int steps = Math.max(2, (int) Math.ceil(sweep / TWO_PI * 72F));
        BufferBuilder buffer = begin();
        Matrix4f matrix = g.pose().last().pose();
        float[] c = rgba(argb);
        for (int i = 0; i <= steps; i++) {
            float angle = from + sweep * i / steps;
            float s = Mth.sin(angle);
            float k = Mth.cos(angle);
            buffer.vertex(matrix, cx + s * outer, cy - k * outer, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
            buffer.vertex(matrix, cx + s * inner, cy - k * inner, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
        }
        end(buffer);
    }

    static void disc(GuiGraphics g, float cx, float cy, float radius, int argb) {
        arc(g, cx, cy, radius, 0F, 0F, TWO_PI, argb);
    }

    /** Отрезок заданной толщины. */
    static void line(GuiGraphics g, float x1, float y1, float x2, float y2, float width, int argb) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = Mth.sqrt(dx * dx + dy * dy);
        if (len < 0.001F) return;
        float nx = -dy / len * width / 2F;
        float ny = dx / len * width / 2F;
        BufferBuilder buffer = begin();
        Matrix4f matrix = g.pose().last().pose();
        float[] c = rgba(argb);
        buffer.vertex(matrix, x1 + nx, y1 + ny, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
        buffer.vertex(matrix, x1 - nx, y1 - ny, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
        buffer.vertex(matrix, x2 + nx, y2 + ny, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
        buffer.vertex(matrix, x2 - nx, y2 - ny, 0F).color(c[0], c[1], c[2], c[3]).endVertex();
        end(buffer);
    }

    static int mix(int from, int to, float t) {
        t = Mth.clamp(t, 0F, 1F);
        int a = (int) Mth.lerp(t, from >>> 24 & 255, to >>> 24 & 255);
        int r = (int) Mth.lerp(t, from >>> 16 & 255, to >>> 16 & 255);
        int g = (int) Mth.lerp(t, from >>> 8 & 255, to >>> 8 & 255);
        int b = (int) Mth.lerp(t, from & 255, to & 255);
        return a << 24 | r << 16 | g << 8 | b;
    }

    /** Тот же цвет с альфой, умноженной на factor. */
    static int fade(int argb, float factor) {
        int a = (int) Mth.clamp((argb >>> 24 & 255) * factor, 0F, 255F);
        return a << 24 | (argb & 0xFFFFFF);
    }

    private static float[] rgba(int argb) {
        return new float[]{(argb >>> 16 & 255) / 255F, (argb >>> 8 & 255) / 255F, (argb & 255) / 255F,
                (argb >>> 24 & 255) / 255F};
    }

    private static BufferBuilder begin() {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        // Полупрозрачные цвета (циферблат, тусклые деления) работают только со смешиванием.
        // Текст Minecraft его выключает, поэтому включаем заново перед каждой фигурой.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        return buffer;
    }

    private static void end(BufferBuilder buffer) {
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.enableCull();
    }
}
