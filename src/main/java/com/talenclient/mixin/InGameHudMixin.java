package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.gui.HudEditorScreen;
import com.talenclient.module.HudModule;
import com.talenclient.module.impl.CustomCrosshairModule;
import com.talenclient.module.impl.LowHealthVignetteModule;
import com.talenclient.module.impl.ScoreboardModule;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void talenclient$customCrosshair(DrawContext context, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        CustomCrosshairModule ch = TalenClient.getInstance().getModuleManager().get(CustomCrosshairModule.class);
        if (ch != null && ch.isEnabled() && TalenClient.getInstance().getCosmeticManager().hasTalenPlus()) {
            ch.renderCrosshair(context, context.getScaledWindowWidth(), context.getScaledWindowHeight());
            ci.cancel();
        }
    }

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void talenclient$hideScoreboard(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        ScoreboardModule sb = TalenClient.getInstance().getModuleManager().get(ScoreboardModule.class);
        if (sb != null && sb.isEnabled() && sb.hideScoreboard.getValue()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void talenclient$renderHud(DrawContext context, float tickDelta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;
        if (mc.currentScreen instanceof HudEditorScreen) return;
        if (TalenClient.getInstance() == null) return;

        // Low HP Alert Edge Vignette (Talen+)
        LowHealthVignetteModule lowHp = TalenClient.getInstance().getModuleManager().get(LowHealthVignetteModule.class);
        if (lowHp != null && lowHp.isEnabled() && TalenClient.getInstance().getCosmeticManager().hasTalenPlus()
                && mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator()) {
            float hp = mc.player.getHealth();
            float thresh = lowHp.thresholdHearts.getValue().floatValue() * 2.0f;
            if (hp > 0 && hp <= thresh) {
                float pulse = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 180.0);
                int alpha = (int) (40 + 55 * pulse);
                int col = (alpha << 24) | 0xDC2626;
                int w = context.getScaledWindowWidth();
                int h = context.getScaledWindowHeight();
                int edge = 10;
                context.fill(0, 0, w, edge, col);
                context.fill(0, h - edge, w, h, col);
                context.fill(0, edge, edge, h - edge, col);
                context.fill(w - edge, edge, w, h - edge, col);
            }
        }

        boolean isPlus = TalenClient.getInstance().getCosmeticManager().hasTalenPlus();
        for (HudModule hud : TalenClient.getInstance().getModuleManager().getHudModules()) {
            if (hud.isEnabled() && (!hud.isRequiresPlus() || isPlus)) {
                hud.renderWrapper(context, tickDelta, false);
            }
        }
    }
}
