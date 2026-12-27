package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class BorderlessModule extends Module {
    public BorderlessModule() {
        super("borderless", "Borderless / Lightshot", "Borderless fullscreen so Lightshot (PrtSc) & Alt-Tab work without F11.", Category.RENDER, true);
    }

    @Override
    public void onEnable() {
        refreshFullscreenState();
    }

    @Override
    public void onDisable() {
        refreshFullscreenState();
    }

    private void refreshFullscreenState() {
        if (mc != null && mc.getWindow() != null && mc.getWindow().isFullscreen()) {
            mc.getWindow().toggleFullscreen();
            mc.getWindow().toggleFullscreen();
        }
    }
}
