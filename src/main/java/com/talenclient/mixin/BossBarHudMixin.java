package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.BossbarModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public class BossBarHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void talenclient$hideBossBar(DrawContext context, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        BossbarModule bb = TalenClient.getInstance().getModuleManager().get(BossbarModule.class);
        if (bb != null && bb.isEnabled()) {
            ci.cancel();
        }
    }
}
