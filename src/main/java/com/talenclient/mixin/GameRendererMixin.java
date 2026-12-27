package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.FovChangerModule;
import com.talenclient.module.impl.NoHurtCamModule;
import com.talenclient.module.impl.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void talenclient$modifyFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (!changingFov || TalenClient.getInstance() == null) return;
        double fov = cir.getReturnValue();

        FovChangerModule fovMod = TalenClient.getInstance().getModuleManager().get(FovChangerModule.class);
        if (fovMod != null && fovMod.isEnabled()) {
            fov = fovMod.applyFov(fov);
        }

        ZoomModule zoom = TalenClient.getInstance().getModuleManager().get(ZoomModule.class);
        if (zoom != null) {
            fov = zoom.modifyFov(fov);
        }

        cir.setReturnValue(fov);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void talenclient$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        NoHurtCamModule mod = TalenClient.getInstance().getModuleManager().get(NoHurtCamModule.class);
        if (mod != null && mod.isEnabled() && TalenClient.getInstance().getCosmeticManager().hasTalenPlus()) {
            ci.cancel();
        }
    }
}
