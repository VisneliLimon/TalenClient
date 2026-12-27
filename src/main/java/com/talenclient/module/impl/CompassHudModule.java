package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public class CompassHudModule extends HudModule {
    private static final String[] DIRS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public CompassHudModule() {
        super("compass", "Compass Bar", "LabyMod-style horizontal direction compass bar.", 180, 8, false, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        this.width = 140;
        this.height = 18;

        if (showBackground.getValue()) {
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0x9912141A, 0x44FFFFFF);
        }

        float yaw = preview ? 180.0f : (mc.player != null ? MathHelper.wrapDegrees(mc.player.getYaw()) : 0.0f);
        if (yaw < 0) yaw += 360.0f;

        int center = width / 2;
        ctx.fill(center, 1, center + 1, 4, RenderUtil.ACCENT);

        int idx = Math.round(yaw / 45.0f) % 8;
        int prevIdx = (idx + 7) % 8;
        int nextIdx = (idx + 1) % 8;

        String left = DIRS[prevIdx];
        String mid = DIRS[idx];
        String right = DIRS[nextIdx];

        int col = resolveTextColor();
        boolean sh = textShadow.getValue();
        ctx.drawText(mc.textRenderer, left, 14, 5, 0xFF9CA3AF, sh);
        ctx.drawText(mc.textRenderer, mid, center - mc.textRenderer.getWidth(mid) / 2, 5, RenderUtil.ACCENT, true);
        ctx.drawText(mc.textRenderer, right, width - 14 - mc.textRenderer.getWidth(right), 5, 0xFF9CA3AF, sh);

        String deg = String.valueOf(Math.round(yaw)) + "°";
        ctx.drawText(mc.textRenderer, deg, center + 16, 5, col, false);
    }
}
