package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class FovChangerModule extends Module {
    public final Setting.NumberSetting customFov;
    public final Setting.BooleanSetting disableDynamicFov;

    public FovChangerModule() {
        super("fov", "FOV Changer", "Adjusts field of view (30-140) and disables dynamic sprint FOV.", Category.RENDER, false);
        this.customFov = addSetting(new Setting.NumberSetting("custom_fov", "FOV", 90.0, 30.0, 140.0, 1.0));
        this.disableDynamicFov = addSetting(new Setting.BooleanSetting("no_dynamic", "Disable Dynamic FOV", true));
    }

    public double applyFov(double vanillaFov) {
        if (!isEnabled()) return vanillaFov;
        if (disableDynamicFov.getValue()) {
            return customFov.getValue();
        }
        // Preserve vanilla dynamic FOV ratio (sprint/potion/bow) relative to vanilla base FOV
        double base = mc.options != null ? mc.options.getFov().getValue() : 70.0;
        if (base <= 0.1) base = 70.0;
        double ratio = vanillaFov / base;
        return customFov.getValue() * ratio;
    }
}
