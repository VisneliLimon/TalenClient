package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class HitColorModule extends Module {
    public final Setting.NumberSetting red;
    public final Setting.NumberSetting green;
    public final Setting.NumberSetting blue;
    public final Setting.NumberSetting alpha;
    public final Setting.BooleanSetting chroma;

    public HitColorModule() {
        super("hitcolor", "Hit Color", "Customize the damage flash color when hitting players and mobs.", Category.RENDER, false);
        this.red = addSetting(new Setting.NumberSetting("red", "Kirmizi (R)", 224.0, 0.0, 255.0, 5.0));
        this.green = addSetting(new Setting.NumberSetting("green", "Yesil (G)", 90.0, 0.0, 255.0, 5.0));
        this.blue = addSetting(new Setting.NumberSetting("blue", "Mavi (B)", 43.0, 0.0, 255.0, 5.0));
        this.alpha = addSetting(new Setting.NumberSetting("alpha", "Opaklik", 0.55, 0.1, 0.9, 0.05));
        this.chroma = addSetting(new Setting.BooleanSetting("chroma", "Chroma (RGB)", false));
    }

    public int getOverlayAbgr() {
        int r, g, b;
        if (chroma.getValue()) {
            float hue = (System.currentTimeMillis() % 3000L) / 3000.0f;
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f);
            r = (rgb >> 16) & 0xFF;
            g = (rgb >> 8) & 0xFF;
            b = rgb & 0xFF;
        } else {
            r = red.getValue().intValue();
            g = green.getValue().intValue();
            b = blue.getValue().intValue();
        }
        // Minecraft OverlayTexture alpha is inverted: 0xFF = opaque, 0x00 = transparent (actually OverlayTexture blends based on (255 - a))
        int a = (int) ((1.0 - alpha.getValue()) * 255.0);
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }
}
