package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.HitColorModule;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayTexture.class)
public class OverlayTextureMixin {
    @Shadow @Final private NativeImageBackedTexture texture;
    @Unique private int talenclient$lastColor = -1308622593; // vanilla default red

    @Inject(method = "setupOverlayColor", at = @At("HEAD"))
    private void talenclient$updateHitColor(CallbackInfo ci) {
        if (TalenClient.getInstance() == null || this.texture == null) return;
        HitColorModule mod = TalenClient.getInstance().getModuleManager().get(HitColorModule.class);
        int desired = (mod != null && mod.isEnabled()) ? mod.getOverlayAbgr() : -1308622593;
        if (desired == talenclient$lastColor) return;
        talenclient$lastColor = desired;

        NativeImage img = this.texture.getImage();
        if (img == null) return;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) {
                img.setColor(x, y, desired);
            }
        }
        this.texture.upload();
    }
}
