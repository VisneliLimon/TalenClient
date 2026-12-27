package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.ClearWaterModule;
import com.talenclient.module.impl.FpsBoostModule;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void talenclient$disableFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance,
                                              boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        if (camera.getSubmersionType() == CameraSubmersionType.WATER) {
            ClearWaterModule cw = TalenClient.getInstance().getModuleManager().get(ClearWaterModule.class);
            if (cw != null && cw.isEnabled()) {
                RenderSystem.setShaderFogStart(Float.MAX_VALUE);
                RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
                return;
            }
        }
        FpsBoostModule boost = TalenClient.getInstance().getModuleManager().get(FpsBoostModule.class);
        if (boost != null && boost.isEnabled() && boost.noFog.getValue()) {
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        }
    }
}
