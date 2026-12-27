package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.module.Setting;
import com.talenclient.util.CpsTracker;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public class KeystrokesHudModule extends HudModule {
    private final Setting.BooleanSetting showMouse;
    private final Setting.BooleanSetting showSpace;

    public KeystrokesHudModule() {
        super("keystrokes", "Keystrokes", "Displays WASD, Space, and mouse key presses.", 8, 134, true);
        this.showMouse = addSetting(new Setting.BooleanSetting("mouse", "Mouse Buttons", true));
        this.showSpace = addSetting(new Setting.BooleanSetting("space", "Space Bar", true));
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int keySize = 22;
        int gap = 2;
        int totalW = keySize * 3 + gap * 2;

        boolean wDown = !preview && mc.options.forwardKey.isPressed();
        boolean aDown = !preview && mc.options.leftKey.isPressed();
        boolean sDown = !preview && mc.options.backKey.isPressed();
        boolean dDown = !preview && mc.options.rightKey.isPressed();
        boolean spaceDown = !preview && mc.options.jumpKey.isPressed();
        boolean lmbDown = !preview && mc.options.attackKey.isPressed();
        boolean rmbDown = !preview && mc.options.useKey.isPressed();

        // Row 1: W
        drawKey(ctx, keySize + gap, 0, keySize, keySize, "W", wDown);
        // Row 2: A S D
        int y2 = keySize + gap;
        drawKey(ctx, 0, y2, keySize, keySize, "A", aDown);
        drawKey(ctx, keySize + gap, y2, keySize, keySize, "S", sDown);
        drawKey(ctx, (keySize + gap) * 2, y2, keySize, keySize, "D", dDown);

        int currentY = y2 + keySize + gap;

        // Optional Mouse Row
        if (showMouse.getValue()) {
            int mouseW = (totalW - gap) / 2;
            int mouseH = 18;
            String lLabel = preview ? "LMB" : (CpsTracker.getLeftCps() > 0 ? CpsTracker.getLeftCps() + " LMB" : "LMB");
            String rLabel = preview ? "RMB" : (CpsTracker.getRightCps() > 0 ? CpsTracker.getRightCps() + " RMB" : "RMB");
            drawKey(ctx, 0, currentY, mouseW, mouseH, lLabel, lmbDown);
            drawKey(ctx, mouseW + gap, currentY, totalW - mouseW - gap, mouseH, rLabel, rmbDown);
            currentY += mouseH + gap;
        }

        // Optional Space Row
        if (showSpace.getValue()) {
            int spaceH = 14;
            drawKey(ctx, 0, currentY, totalW, spaceH, "---", spaceDown);
            currentY += spaceH;
        } else {
            currentY -= gap;
        }

        this.width = totalW;
        this.height = currentY;
    }

    private void drawKey(DrawContext ctx, int x, int y, int w, int h, String label, boolean pressed) {
        int bg = pressed ? 0xCCF3F4F6 : (showBackground.getValue() ? 0x9912141A : 0x4412141A);
        int border = pressed ? RenderUtil.ACCENT : 0x44FFFFFF;
        RenderUtil.drawFeatherBox(ctx, x, y, w, h, bg, border);

        int textColor = pressed ? 0xFF101218 : resolveTextColor();
        int tw = mc.textRenderer.getWidth(label);
        int tx = x + (w - tw) / 2;
        int ty = y + (h - mc.textRenderer.fontHeight) / 2 + 1;
        ctx.drawText(mc.textRenderer, label, tx, ty, textColor, !pressed && textShadow.getValue());
    }
}
