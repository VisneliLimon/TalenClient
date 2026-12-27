package com.talenclient.module.impl;

import com.talenclient.TalenClient;
import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class ZoomModule extends Module {
    public final Setting.NumberSetting zoomFov;
    public final Setting.BooleanSetting smoothZoom;
    public final Setting.BooleanSetting scrollZoom;
    public final Setting.BooleanSetting smoothSensitivity;

    private double currentZoomFactor = 1.0;
    private double scrollMultiplier = 1.0;
    private boolean wasZooming = false;

    public ZoomModule() {
        super("zoom", "OptiFine Zoom+", "Hold C to smoothly zoom + scroll wheel (2x-12x) & smooth camera.", Category.RENDER, true);
        this.zoomFov = addSetting(new Setting.NumberSetting("fov_divisor", "Zoom Power", 4.0, 2.0, 8.0, 0.5));
        this.smoothZoom = addSetting(new Setting.BooleanSetting("smooth", "Smooth Transition", true));
        this.scrollZoom = addSetting(new Setting.BooleanSetting("scroll_zoom", "Scroll Zoom", true));
        this.smoothSensitivity = addSetting(new Setting.BooleanSetting("smooth_sens", "Yavas Fare (Cinematic)", true));
    }

    public boolean isZooming() {
        return isEnabled()
                && TalenClient.getInstance() != null
                && TalenClient.getInstance().getZoomKey() != null
                && TalenClient.getInstance().getZoomKey().isPressed()
                && mc.currentScreen == null;
    }

    public boolean onScroll(double vertical) {
        if (!isZooming() || !scrollZoom.getValue()) return false;
        if (vertical > 0) scrollMultiplier = Math.min(3.0, scrollMultiplier * 1.18);
        else if (vertical < 0) scrollMultiplier = Math.max(0.5, scrollMultiplier / 1.18);
        return true;
    }

    public double getSensitivityScale() {
        double effectiveDivisor = Math.max(1.5, Math.min(12.0, zoomFov.getValue() * scrollMultiplier));
        return Math.max(0.18, 1.0 / Math.sqrt(effectiveDivisor));
    }

    public double modifyFov(double baseFov) {
        boolean zooming = isZooming();
        if (!zooming && wasZooming) {
            scrollMultiplier = 1.0;
        }
        wasZooming = zooming;

        double effectiveDivisor = Math.max(1.5, Math.min(12.0, zoomFov.getValue() * scrollMultiplier));
        double target = zooming ? (1.0 / effectiveDivisor) : 1.0;
        if (smoothZoom.getValue()) {
            currentZoomFactor += (target - currentZoomFactor) * 0.25;
            if (Math.abs(target - currentZoomFactor) < 0.001) {
                currentZoomFactor = target;
            }
        } else {
            currentZoomFactor = target;
        }
        return baseFov * currentZoomFactor;
    }
}
