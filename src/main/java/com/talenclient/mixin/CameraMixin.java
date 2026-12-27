package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.FreelookModule;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V", shift = At.Shift.AFTER))
    private void talenclient$freelookCamera(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        FreelookModule fl = TalenClient.getInstance().getModuleManager().get(FreelookModule.class);
        if (fl != null && fl.isFreelooking()) {
            this.setRotation(fl.getCameraYaw(), fl.getCameraPitch());
        }
    }
}
