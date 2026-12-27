package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.util.Locale;

public class SpeedHudModule extends HudModule {
    public SpeedHudModule() {
        super("speed", "Speed (BPS)", "Shows movement & Elytra flight speed in blocks per second.", 80, 30, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        double bps = 32.4;
        if (!preview && mc.player != null) {
            double dx = mc.player.getX() - mc.player.prevX;
            double dy = mc.player.getY() - mc.player.prevY;
            double dz = mc.player.getZ() - mc.player.prevZ;
            bps = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
        }
        drawTextHudBox(ctx, String.format(Locale.US, "%.1f BPS", bps));
    }
}
