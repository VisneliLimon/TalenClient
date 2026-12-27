package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.module.Setting;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Direction;

public class CoordsHudModule extends HudModule {
    private final Setting.BooleanSetting showDirection;

    public CoordsHudModule() {
        super("coords", "Coordinates", "Displays your current X, Y, Z coordinates.", 8, 76, true);
        this.showDirection = addSetting(new Setting.BooleanSetting("direction", "Show Facing", true));
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int px = 120, py = 64, pz = -340;
        String facing = "N";
        if (!preview && mc.player != null) {
            px = mc.player.getBlockX();
            py = mc.player.getBlockY();
            pz = mc.player.getBlockZ();
            Direction dir = mc.player.getHorizontalFacing();
            facing = dir.getName().substring(0, 1).toUpperCase();
        }

        String line1 = "X: " + px;
        String line2 = "Y: " + py;
        String line3 = "Z: " + pz;
        String line4 = showDirection.getValue() ? ("Dir: " + facing) : null;

        int maxW = Math.max(mc.textRenderer.getWidth(line1),
                Math.max(mc.textRenderer.getWidth(line2), mc.textRenderer.getWidth(line3)));
        if (line4 != null) {
            maxW = Math.max(maxW, mc.textRenderer.getWidth(line4));
        }

        int padX = 6;
        int padY = 5;
        int lineH = mc.textRenderer.fontHeight + 2;
        int lines = line4 != null ? 4 : 3;

        this.width = maxW + padX * 2;
        this.height = lines * lineH + padY * 2 - 2;

        if (showBackground.getValue()) {
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0x9912141A, 0x44FFFFFF);
        }

        int color = resolveTextColor();
        boolean shadow = textShadow.getValue();
        ctx.drawText(mc.textRenderer, line1, padX, padY, color, shadow);
        ctx.drawText(mc.textRenderer, line2, padX, padY + lineH, color, shadow);
        ctx.drawText(mc.textRenderer, line3, padX, padY + lineH * 2, color, shadow);
        if (line4 != null) {
            ctx.drawText(mc.textRenderer, line4, padX, padY + lineH * 3, color, shadow);
        }
    }
}
