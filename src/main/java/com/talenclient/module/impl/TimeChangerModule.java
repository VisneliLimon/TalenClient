package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class TimeChangerModule extends Module {
    public final Setting.NumberSetting customTime;

    public TimeChangerModule() {
        super("timechanger", "Time Changer", "Override world sky time (0=Morning, 6000=Noon, 13000=Sunset, 18000=Night).", Category.RENDER, false, true);
        this.customTime = addSetting(new Setting.NumberSetting("time_ticks", "Sky Time", 6000.0, 0.0, 23000.0, 1000.0));
    }

    public long getCustomTimeTicks() {
        return customTime.getValue().longValue();
    }
}
