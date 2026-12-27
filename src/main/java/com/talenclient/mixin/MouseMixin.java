package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.ZoomModule;
import com.talenclient.util.CpsTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void talenclient$onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen != null) return;

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            CpsTracker.recordLeftClick();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            CpsTracker.recordRightClick();
        }
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void talenclient$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        ZoomModule zoom = TalenClient.getInstance().getModuleManager().get(ZoomModule.class);
        if (zoom != null && zoom.onScroll(vertical)) {
            ci.cancel();
        }
    }
}
