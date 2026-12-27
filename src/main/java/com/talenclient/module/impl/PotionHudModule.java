package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class PotionHudModule extends HudModule {
    public PotionHudModule() {
        super("potions", "Potion Effects", "Shows active potion effects and remaining timers.", 8, 234, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        List<String> lines = new ArrayList<>();
        if (preview) {
            lines.add("Speed II  02:14");
            lines.add("Strength II  01:45");
            lines.add("Fire Res  06:30");
        } else if (mc.player != null) {
            for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                String name = eff.getEffectType().getName().getString();
                int amp = eff.getAmplifier() + 1;
                String roman = amp == 1 ? "" : (amp == 2 ? " II" : (amp == 3 ? " III" : " " + amp));
                int secs = eff.getDuration() / 20;
                String time = eff.isInfinite() ? "Inf" : String.format("%02d:%02d", secs / 60, secs % 60);
                lines.add(name + roman + "  " + time);
            }
        }

        if (lines.isEmpty()) {
            this.width = 76;
            this.height = 18;
            return;
        }

        int maxW = 0;
        for (String line : lines) {
            maxW = Math.max(maxW, mc.textRenderer.getWidth(line));
        }

        int padX = 6;
        int padY = 5;
        int lineH = mc.textRenderer.fontHeight + 2;
        this.width = maxW + padX * 2;
        this.height = lines.size() * lineH + padY * 2 - 2;

        if (showBackground.getValue()) {
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0x9912141A, 0x44FFFFFF);
        }

        int color = resolveTextColor();
        boolean shadow = textShadow.getValue();
        int y = padY;
        for (String line : lines) {
            ctx.drawText(mc.textRenderer, line, padX, y, color, shadow);
            y += lineH;
        }
    }
}
