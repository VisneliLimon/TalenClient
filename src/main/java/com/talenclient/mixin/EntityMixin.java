package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.FreelookModule;
import com.talenclient.module.impl.ZoomModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void talenclient$freelookAndZoomLook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player != (Object) this) return;

        FreelookModule fl = TalenClient.getInstance().getModuleManager().get(FreelookModule.class);
        if (fl != null && fl.isFreelooking()) {
            fl.addRotation(cursorDeltaX, cursorDeltaY);
            ci.cancel();
            return;
        }

        // Smooth reduced sensitivity while zoomed in with OptiFine Zoom!
        ZoomModule zoom = TalenClient.getInstance().getModuleManager().get(ZoomModule.class);
        if (zoom != null && zoom.isZooming() && zoom.smoothSensitivity.getValue()) {
            double scale = zoom.getSensitivityScale();
            float f = (float) (cursorDeltaY * 0.15 * scale);
            float g = (float) (cursorDeltaX * 0.15 * scale);
            mc.player.setPitch(Math.max(-90.0f, Math.min(90.0f, mc.player.getPitch() + f)));
            mc.player.setYaw(mc.player.getYaw() + g);
            ci.cancel();
        }
    }
}
