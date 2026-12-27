package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class LowFireModule extends Module {
    public final Setting.NumberSetting fireOffset;

    public LowFireModule() {
        super("lowfire", "Low Fire", "Lowers the 1st-person burning fire overlay so it never blocks PvP aim.", Category.RENDER, true);
        this.fireOffset = addSetting(new Setting.NumberSetting("offset", "Ates Alcakligi", 0.35, 0.1, 0.55, 0.05));
    }
}
