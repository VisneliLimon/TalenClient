package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class LowHealthVignetteModule extends Module {
    public final Setting.NumberSetting thresholdHearts;

    public LowHealthVignetteModule() {
        super("lowhp", "Low HP Alert", "Subtle pulsing red edge vignette when health drops low.", Category.RENDER, false, true);
        this.thresholdHearts = addSetting(new Setting.NumberSetting("threshold", "Min Hearts", 4.0, 2.0, 8.0, 0.5));
    }
}
