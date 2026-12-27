package com.talenclient.util;

import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public final class RenderUtil {
    // TalenClient Matte Obsidian & Ember palette
    public static final int ACCENT = 0xFFE05A2B;         // Matte ember orange
    public static final int ACCENT_HOVER = 0xFFF06D3E;
    public static final int BG_DARK = 0xEB0E0F12;        // Deep matte obsidian
    public static final int BG_SIDEBAR = 0xF20A0B0E;
    public static final int BG_CARD = 0xE015171C;
    public static final int BG_CARD_HOVER = 0xEB1D2027;
    public static final int BORDER_SUBTLE = 0x29FFFFFF;
    public static final int BORDER_ACTIVE = 0xFFE05A2B;
    public static final int TEXT_PRIMARY = 0xFFF2F2F2;
    public static final int TEXT_SECONDARY = 0xFF8E929B;

    private RenderUtil() {}

    /**
     * Draws a sleek rounded-corner box (1px chamfered corners) with a 1px subtle border.
     */
    public static void drawFeatherBox(DrawContext ctx, int x, int y, int w, int h, int bgColor, int borderColor) {
        if (w <= 2 || h <= 2) {
            ctx.fill(x, y, x + w, y + h, bgColor);
            return;
        }
        // Main fill excluding the 4 corner pixels
        ctx.fill(x + 1, y, x + w - 1, y + h, bgColor);
        ctx.fill(x, y + 1, x + 1, y + h - 1, bgColor);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, bgColor);

        if (borderColor != 0) {
            // Top & bottom edges
            ctx.fill(x + 1, y, x + w - 1, y + 1, borderColor);
            ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, borderColor);
            // Left & right edges
            ctx.fill(x, y + 1, x + 1, y + h - 1, borderColor);
            ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);
        }
    }

    /**
     * Draws a larger rounded-corner panel (2px corner bevel) for the Mod Menu window.
     */
    public static void drawRoundedPanel(DrawContext ctx, int x, int y, int w, int h, int bgColor, int borderColor) {
        if (w <= 4 || h <= 4) {
            drawFeatherBox(ctx, x, y, w, h, bgColor, borderColor);
            return;
        }
        // Center body
        ctx.fill(x + 2, y, x + w - 2, y + h, bgColor);
        ctx.fill(x + 1, y + 1, x + 2, y + h - 1, bgColor);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, bgColor);
        ctx.fill(x, y + 2, x + 1, y + h - 2, bgColor);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, bgColor);

        if (borderColor != 0) {
            ctx.fill(x + 2, y, x + w - 2, y + 1, borderColor);
            ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, borderColor);
            ctx.fill(x, y + 2, x + 1, y + h - 2, borderColor);
            ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, borderColor);
            // Corner pixels
            ctx.fill(x + 1, y + 1, x + 2, y + 2, borderColor);
            ctx.fill(x + w - 2, y + 1, x + w - 1, y + 2, borderColor);
            ctx.fill(x + 1, y + h - 2, x + 2, y + h - 1, borderColor);
            ctx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, borderColor);
        }
    }

    /**
     * Draws a modern pill-style toggle switch.
     */
    public static void drawToggleSwitch(DrawContext ctx, int x, int y, int w, int h, boolean enabled) {
        int trackColor = enabled ? ACCENT : 0xFF2D3342;
        int borderColor = enabled ? 0x66FF8FA0 : 0x33FFFFFF;
        drawFeatherBox(ctx, x, y, w, h, trackColor, borderColor);

        int knobSize = h - 4;
        int knobX = enabled ? (x + w - knobSize - 2) : (x + 2);
        int knobY = y + 2;
        drawFeatherBox(ctx, knobX, knobY, knobSize, knobSize, 0xFFFFFFFF, 0);
    }

    public static int getChromaColor(long offsetMs) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 3000L) / 3000.0f;
        return 0xFF000000 | (Color.HSBtoRGB(hue, 0.75f, 1.0f) & 0xFFFFFF);
    }
}
