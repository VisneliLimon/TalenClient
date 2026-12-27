package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;
import java.util.Optional;
import java.util.function.Consumer;

@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Unique
    private static final Identifier TALEN_SPLASH_LOGO = new Identifier(TalenClient.MOD_ID, "splash_logo_native");
    @Unique
    private static boolean talenclient$logoLoaded = false;

    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private ResourceReload reload;
    @Shadow @Final private Consumer<Optional<Throwable>> exceptionHandler;
    @Shadow @Final private boolean reloading;
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;
    @Shadow private long reloadStartTime;

    @Unique
    private void ensureLogoLoaded() {
        if (talenclient$logoLoaded) return;
        talenclient$logoLoaded = true;
        try (InputStream is = TalenClient.class.getResourceAsStream("/assets/talenclient/icon.png")) {
            if (is != null) {
                NativeImage img = NativeImage.read(is);
                NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
                this.client.getTextureManager().registerTexture(TALEN_SPLASH_LOGO, tex);
            }
        } catch (Exception e) {
            TalenClient.LOGGER.warn("Failed to load TalenClient splash logo", e);
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void talenclient$renderSplash(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ensureLogoLoaded();

        int width = ctx.getScaledWindowWidth();
        int height = ctx.getScaledWindowHeight();
        long now = Util.getMeasuringTimeMs();

        if (this.reloading && this.reloadStartTime == -1L) {
            this.reloadStartTime = now;
        }

        float fadeOut = this.reloadCompleteTime > -1L ? (float) (now - this.reloadCompleteTime) / 1000.0F : -1.0F;
        float fadeIn = this.reloadStartTime > -1L ? (float) (now - this.reloadStartTime) / 500.0F : -1.0F;

        float alpha;
        if (fadeOut >= 1.0F) {
            if (this.client.currentScreen != null) {
                this.client.currentScreen.render(ctx, 0, 0, delta);
            }
            alpha = 1.0F - MathHelper.clamp(fadeOut - 1.0F, 0.0F, 1.0F);
        } else if (this.reloading) {
            if (this.client.currentScreen != null && fadeIn < 1.0F) {
                this.client.currentScreen.render(ctx, mouseX, mouseY, delta);
            }
            alpha = MathHelper.clamp(fadeIn, 0.0F, 1.0F);
        } else {
            alpha = 1.0F;
        }

        int aInt = MathHelper.ceil(alpha * 255.0F);
        if (aInt > 2) {
            // Matte Obsidian background (#0A0B0E)
            int bgColor = (aInt << 24) | 0x0A0B0E;
            ctx.fill(0, 0, width, height, bgColor);

            // Subtle top ember accent line
            int accentColor = (aInt << 24) | 0xE05A2B;
            ctx.fill(0, 0, width, 2, accentColor);

            // Centered TalenClient Logo
            int logoSize = 68;
            int logoX = (width - logoSize) / 2;
            int logoY = (height / 2) - 56;
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
            ctx.drawTexture(TALEN_SPLASH_LOGO, logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            // Smooth progress bar
            float targetProgress = this.reload.getProgress();
            this.progress = MathHelper.clamp(this.progress * 0.95F + targetProgress * 0.05F, 0.0F, 1.0F);

            int barW = Math.min(220, width - 80);
            int barH = 4;
            int barX = (width - barW) / 2;
            int barY = (height / 2) + 34;

            int trackColor = (aInt << 24) | 0x1E212A;
            ctx.fill(barX, barY, barX + barW, barY + barH, trackColor);
            int fillW = Math.round(barW * this.progress);
            if (fillW > 0) {
                ctx.fill(barX, barY, barX + fillW, barY + barH, accentColor);
            }
        }

        if (fadeOut >= 2.0F) {
            this.client.setOverlay(null);
        }

        if (this.reloadCompleteTime == -1L && this.reload.isComplete() && (!this.reloading || fadeIn >= 2.0F)) {
            try {
                this.reload.throwException();
                this.exceptionHandler.accept(Optional.empty());
            } catch (Throwable t) {
                this.exceptionHandler.accept(Optional.of(t));
            }

            this.reloadCompleteTime = Util.getMeasuringTimeMs();
            if (this.client.currentScreen != null) {
                this.client.currentScreen.init(this.client, this.client.getWindow().getScaledWidth(), this.client.getWindow().getScaledHeight());
            }
        }

        ci.cancel();
    }
}
