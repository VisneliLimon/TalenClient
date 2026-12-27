package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public class CustomCrosshairModule extends Module {
    public final Setting.NumberSetting size;
    public final Setting.NumberSetting gap;
    public final Setting.NumberSetting thickness;
    public final Setting.BooleanSetting centerDot;
    public final Setting.BooleanSetting chroma;

    public CustomCrosshairModule() {
        super("crosshair", "Custom Crosshair", "Clean customizable PvP crosshair (size, gap, dot, chroma).", Category.RENDER, false, true);
        this.size = addSetting(new Setting.NumberSetting("size", "Arm Length", 5.0, 2.0, 12.0, 1.0));
        this.gap = addSetting(new Setting.NumberSetting("gap", "Center Gap", 2.0, 0.0, 6.0, 1.0));
        this.thickness = addSetting(new Setting.NumberSetting("thickness", "Thickness", 1.0, 1.0, 3.0, 1.0));
        this.centerDot = addSetting(new Setting.BooleanSetting("dot", "Center Dot", true));
        this.chroma = addSetting(new Setting.BooleanSetting("chroma", "Chroma Color", false));
    }

    public void renderCrosshair(DrawContext ctx, int screenW, int screenH) {
        int cx = screenW / 2;
        int cy = screenH / 2;
        int len = size.getValue().intValue();
        int g = gap.getValue().intValue();
        int t = thickness.getValue().intValue();
        int halfT = t / 2;
        int col = chroma.getValue() ? RenderUtil.getChromaColor(0) : RenderUtil.ACCENT;

        // Top
        ctx.fill(cx - halfT, cy - g - len, cx - halfT + t, cy - g, col);
        // Bottom
        ctx.fill(cx - halfT, cy + g + 1, cx - halfT + t, cy + g + 1 + len, col);
        // Left
        ctx.fill(cx - g - len, cy - halfT, cx - g, cy - halfT + t, col);
        // Right
        ctx.fill(cx + g + 1, cy - halfT, cx + g + 1 + len, cy - halfT + t, col);

        if (centerDot.getValue()) {
            ctx.fill(cx - halfT, cy - halfT, cx - halfT + t, cy - halfT + t, 0xFFFFFFFF);
        }
    }
}
