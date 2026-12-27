package com.talenclient.mixin;

import com.talenclient.gui.TalenTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "getWindowTitle", at = @At("HEAD"), cancellable = true)
    private void talenclient$windowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue("TalenClient 1.20.1");
    }

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen talenclient$replaceTitleScreen(Screen screen) {
        if (screen instanceof TitleScreen) {
            return new TalenTitleScreen();
        }
        return screen;
    }
}
