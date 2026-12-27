package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class ToggleSprintModule extends Module {
    public ToggleSprintModule() {
        super("togglesprint", "Toggle Sprint", "Automatically keeps sprinting active while moving forward.", Category.MOVEMENT, true);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.options != null) {
            if (mc.options.forwardKey.isPressed() && !mc.player.isSneaking() && !mc.player.horizontalCollision) {
                mc.player.setSprinting(true);
            }
        }
    }
}
