package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.FullbrightModule;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void talenclient$fullbright(DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (TalenClient.getInstance() == null) return;
        FullbrightModule fb = TalenClient.getInstance().getModuleManager().get(FullbrightModule.class);
        if (fb != null && fb.isEnabled()) {
            cir.setReturnValue(1.0f);
        }
    }
}
