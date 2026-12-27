package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.module.Setting;
import com.talenclient.util.CpsTracker;
import net.minecraft.client.gui.DrawContext;

public class CpsHudModule extends HudModule {
    private final Setting.BooleanSetting showRightClick;

    public CpsHudModule() {
        super("cps", "CPS Counter", "Shows your left and right clicks per second.", 8, 30, true);
        this.showRightClick = addSetting(new Setting.BooleanSetting("show_rc", "Show Right Click", true));
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int lmb = preview ? 12 : CpsTracker.getLeftCps();
        int rmb = preview ? 8 : CpsTracker.getRightCps();
        String text = showRightClick.getValue()
                ? (lmb + " | " + rmb + " CPS")
                : (lmb + " CPS");
        drawTextHudBox(ctx, text);
    }
}
