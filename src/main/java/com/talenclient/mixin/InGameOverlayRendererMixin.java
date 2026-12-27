package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.LowFireModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void talenclient$lowFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        LowFireModule lf = TalenClient.getInstance().getModuleManager().get(LowFireModule.class);
        if (lf != null && lf.isEnabled()) {
            matrices.translate(0.0, -lf.fireOffset.getValue(), 0.0);
        }
    }
}
