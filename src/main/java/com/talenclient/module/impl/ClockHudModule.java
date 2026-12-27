package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClockHudModule extends HudModule {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ClockHudModule() {
        super("clock", "Real Clock", "Displays your system local time.", 80, 8, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        String time = LocalTime.now().format(FORMATTER);
        drawTextHudBox(ctx, time);
    }
}
