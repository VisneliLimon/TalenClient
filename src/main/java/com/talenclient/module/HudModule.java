package com.talenclient.module;

import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    private float x;
    private float y;
    protected int width = 64;
    protected int height = 18;

    public final Setting.BooleanSetting showBackground;
    public final Setting.BooleanSetting chroma;
    public final Setting.BooleanSetting textShadow;
    public final Setting.NumberSetting scale;

    private int textColor = 0xFFFFFF;

    protected HudModule(String id, String name, String description, float defaultX, float defaultY, boolean defaultEnabled) {
        this(id, name, description, defaultX, defaultY, defaultEnabled, false);
    }

    protected HudModule(String id, String name, String description, float defaultX, float defaultY, boolean defaultEnabled, boolean requiresPlus) {
        super(id, name, description, Category.HUD, defaultEnabled, requiresPlus);
        this.x = defaultX;
        this.y = defaultY;
        this.textColor = defaultColorForId(id);
        this.showBackground = addSetting(new Setting.BooleanSetting("background", "Background", true));
        this.chroma = addSetting(new Setting.BooleanSetting("chroma", "Chroma Text", false));
        this.textShadow = addSetting(new Setting.BooleanSetting("shadow", "Text Shadow", true));
        this.scale = addSetting(new Setting.NumberSetting("scale", "Scale", 1.0, 0.5, 2.5, 0.1));
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public float getScale() {
        return scale.getValue().floatValue();
    }

    public float getScaledWidth() {
        return width * getScale();
    }

    public float getScaledHeight() {
        return height * getScale();
    }

    public int getTextColor() {
        return textColor;
    }

    public void setTextColor(int textColor) {
        this.textColor = textColor & 0xFFFFFF;
    }

    protected int resolveTextColor() {
        if (chroma.getValue()) {
            return RenderUtil.getChromaColor(0);
        }
        return 0xFF000000 | textColor;
    }

    public void renderWrapper(DrawContext ctx, float tickDelta, boolean preview) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        float s = getScale();
        ctx.getMatrices().scale(s, s, 1.0f);
        render(ctx, tickDelta, preview);
        ctx.getMatrices().pop();
    }

    public static int defaultColorForId(String id) {
        if (id == null) return 0xF2F2F2;
        return switch (id) {
            case "fps" -> 0x34D399;        // Emerald Green
            case "cps" -> 0x38BDF8;        // Sky Blue
            case "ping" -> 0xF59E0B;       // Amber
            case "coords" -> 0xA855F7;     // Violet
            case "keystrokes" -> 0xE05A2B; // Ember Orange
            case "armor" -> 0x60A5FA;      // Cobalt Blue
            case "potions" -> 0xF472B6;    // Sakura Pink
            case "speed" -> 0x2DD4BF;      // Teal
            case "compass" -> 0xFACC15;    // Gold
            case "targethud" -> 0xEF4444;  // Crimson
            case "biome" -> 0x4ADE80;      // Lime
            case "serverip" -> 0x818CF8;   // Indigo
            case "memory" -> 0xFB923C;     // Warm Orange
            case "clock" -> 0xCBD5E1;      // Silver
            case "wallet" -> 0x22C55E;     // Money Green
            case "minetimer" -> 0xFACC15;  // VIP Gold
            case "combo" -> 0xF97316;      // Flame Orange
            case "reach" -> 0x06B6D4;      // Neon Cyan
            case "waypoints" -> 0xEC4899;  // Hot Pink
            case "itemcounter" -> 0xFBBF24;// Totem Gold
            case "cooldown" -> 0xC084FC;   // Pearl Purple
            default -> 0x38BDF8;
        };
    }

    protected void drawTextHudBox(DrawContext ctx, String text) {
        int textW = mc.textRenderer.getWidth(text);
        int padX = 7;
        int padY = 4;
        this.width = textW + padX * 2 + 2;
        this.height = mc.textRenderer.fontHeight + padY * 2;

        int col = resolveTextColor();
        if (showBackground.getValue()) {
            int subtleBorder = (0x66 << 24) | (col & 0xFFFFFF);
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0xAA101218, subtleBorder);
            // Sleek 2px colored left accent bar
            ctx.fill(0, 1, 2, height - 1, col);
        }
        ctx.drawText(mc.textRenderer, text, padX + 1, padY, col, textShadow.getValue());
    }

    public abstract void render(DrawContext ctx, float tickDelta, boolean preview);

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + getScaledWidth() && mouseY >= y && mouseY <= y + getScaledHeight();
    }
}
