package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class NoHurtCamModule extends Module {
    public NoHurtCamModule() {
        super("nohurtcam", "No Hurt Cam", "Removes screen shake when taking damage for cleaner PvP aim.", Category.RENDER, false, true);
    }
}
