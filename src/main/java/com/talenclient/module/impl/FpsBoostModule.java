package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public class FpsBoostModule extends Module {
    public final Setting.BooleanSetting maxFpsPreset;
    public final Setting.BooleanSetting crispPixelBlocks;
    public final Setting.BooleanSetting noFog;

    private boolean appliedOnce = false;

    public FpsBoostModule() {
        super("fpsboost", "FPS Booster", "Max FPS preset, crisp pixelated blocks, and zero fog.", Category.RENDER, true);
        this.maxFpsPreset = addSetting(new Setting.BooleanSetting("max_fps", "Max FPS Preset", true));
        this.crispPixelBlocks = addSetting(new Setting.BooleanSetting("crisp_pixel", "Crisp Pixel Blocks", true));
        this.noFog = addSetting(new Setting.BooleanSetting("no_fog", "No Fog", true));
    }

    @Override
    public void onEnable() {
        appliedOnce = false;
    }

    @Override
    public void onTick() {
        if (mc.options == null) return;

        if (!appliedOnce) {
            appliedOnce = true;
            applySettings();
        }
    }

    private void applySettings() {
        if (mc.options == null) return;

        if (maxFpsPreset.getValue()) {
            mc.options.getMaxFps().setValue(260); // Unlimited FPS
            mc.options.getEnableVsync().setValue(false);
            mc.options.getEntityShadows().setValue(false);
            mc.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            mc.options.getGraphicsMode().setValue(GraphicsMode.FAST);
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
            mc.options.getBiomeBlendRadius().setValue(0);
        }

        if (crispPixelBlocks.getValue()) {
            // Mipmap 0 + Flat crisp lighting gives clean, slightly pixelated block edges and extra FPS
            boolean needsReload = mc.options.getMipmapLevels().getValue() != 0;
            mc.options.getMipmapLevels().setValue(0);
            mc.options.getAo().setValue(false);
            if (needsReload && mc.worldRenderer != null) {
                mc.reloadResources();
            }
        }
    }
}
