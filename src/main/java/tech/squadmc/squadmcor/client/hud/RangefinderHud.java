package tech.squadmc.squadmcor.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Set;

/**
 * Показания дальномера "LGR: N m" в прицелах техники. Рисуются вверху по центру экрана и только у техники,
 * у которой в реальности есть встроенный дальномер. У остальной (BMP-1, BTR, BRDM и т.п.) надпись не выводится.
 * Чтобы выдать или забрать дальномер у машины, добавь или убери её id в BUILT_IN (id - имя класса оверлея
 * без "ReticleOverlay"/"Overlay", строчными: t80ReticleOverlay -> "t80").
 */
public final class RangefinderHud {
    private static final Set<String> BUILT_IN = Set.of(
            "t80", "t72av", "t64", "m1a2", "leopard", "sprut",
            "puma", "bradley", "strykerm2", "bmp2m", "bmd4", "fenek");

    /** Где по высоте экрана центр надписи (доля высоты). */
    private static final float CENTER_Y = 0.153F;

    private RangefinderHud() {
    }

    public static void draw(GuiGraphics g, Minecraft mc, String vehicleId, String text, int width, int height, int color) {
        if (!BUILT_IN.contains(vehicleId)) return;
        g.drawCenteredString(mc.font, text, width / 2, Math.round(height * CENTER_Y) - mc.font.lineHeight / 2, color);
    }
}
