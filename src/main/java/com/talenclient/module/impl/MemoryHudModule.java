package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

public class MemoryHudModule extends HudModule {
    public MemoryHudModule() {
        super("memory", "RAM Usage", "Displays live allocated JVM memory percentage.", 80, 96, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory();
        long used = rt.totalMemory() - rt.freeMemory();
        int pct = preview ? 42 : (int) Math.round((used * 100.0) / Math.max(1L, max));
        drawTextHudBox(ctx, "RAM: " + pct + "%");
    }
}
