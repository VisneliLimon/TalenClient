package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

public class FpsHudModule extends HudModule {
    public FpsHudModule() {
        super("fps", "FPS Display", "Shows your current frames per second.", 8, 8, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int fps = mc.getCurrentFps();
        drawTextHudBox(ctx, fps + " FPS");
    }
}
