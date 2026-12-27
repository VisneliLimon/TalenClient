package com.talenclient.mixin;

import com.talenclient.TalenClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {

    private Identifier talenclient$resolveCape() {
        if (TalenClient.getInstance() == null) return null;
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (mc != null && mc.player == self) {
            return TalenClient.getInstance().getCosmeticManager().getCapeTexture();
        }
        return TalenClient.getInstance().getCosmeticManager().getCapeTextureForPlayer(self.getUuid());
    }

    private Identifier talenclient$resolveElytra() {
        if (TalenClient.getInstance() == null) return null;
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (mc != null && mc.player == self) {
            return TalenClient.getInstance().getCosmeticManager().getElytraTexture();
        }
        return TalenClient.getInstance().getCosmeticManager().getElytraTextureForPlayer(self.getUuid());
    }

    @Inject(method = "canRenderCapeTexture", at = @At("HEAD"), cancellable = true)
    private void talenclient$canRenderCape(CallbackInfoReturnable<Boolean> cir) {
        if (talenclient$resolveCape() != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getCapeTexture", at = @At("HEAD"), cancellable = true)
    private void talenclient$getCape(CallbackInfoReturnable<Identifier> cir) {
        Identifier cape = talenclient$resolveCape();
        if (cape != null) {
            cir.setReturnValue(cape);
        }
    }

    @Inject(method = "canRenderElytraTexture", at = @At("HEAD"), cancellable = true)
    private void talenclient$canRenderElytra(CallbackInfoReturnable<Boolean> cir) {
        if (talenclient$resolveElytra() != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getElytraTexture", at = @At("HEAD"), cancellable = true)
    private void talenclient$getElytra(CallbackInfoReturnable<Identifier> cir) {
        Identifier elytra = talenclient$resolveElytra();
        if (elytra != null) {
            cir.setReturnValue(elytra);
        }
    }

    @Inject(method = "getSkinTexture", at = @At("HEAD"), cancellable = true)
    private void talenclient$getSkin(CallbackInfoReturnable<Identifier> cir) {
        if (TalenClient.getInstance() == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (mc != null && mc.player == self) {
            Identifier skin = TalenClient.getInstance().getCosmeticManager().getSkinTexture();
            if (skin != null) {
                cir.setReturnValue(skin);
            }
        }
    }

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void talenclient$getModel(CallbackInfoReturnable<String> cir) {
        if (TalenClient.getInstance() == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (mc != null && mc.player == self && TalenClient.getInstance().getCosmeticManager().getSkinTexture() != null) {
            cir.setReturnValue("default");
        }
    }
}
