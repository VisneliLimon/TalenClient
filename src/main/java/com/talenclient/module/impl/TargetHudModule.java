package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Locale;

public class TargetHudModule extends HudModule {
    public TargetHudModule() {
        super("targethud", "Target Info HUD", "Shows name, HP bar, and distance of the entity under your crosshair.", 180, 32, false, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        String name;
        float hp;
        float maxHp;
        double dist;

        if (preview) {
            name = "TalenOpponent";
            hp = 14.5f;
            maxHp = 20.0f;
            dist = 3.2;
        } else {
            if (mc.player == null || !(mc.crosshairTarget instanceof EntityHitResult ehr) || !(ehr.getEntity() instanceof LivingEntity living)) {
                this.width = 128;
                this.height = 32;
                return;
            }
            name = living.getName().getString();
            hp = living.getHealth();
            maxHp = Math.max(1.0f, living.getMaxHealth());
            dist = mc.player.distanceTo(living);
        }

        this.width = 132;
        this.height = 34;

        if (showBackground.getValue()) {
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0xB80E0F12, RenderUtil.ACCENT);
        }

        String trimmed = mc.textRenderer.trimToWidth(name, 88);
        ctx.drawText(mc.textRenderer, trimmed, 7, 5, resolveTextColor(), textShadow.getValue());

        String distStr = String.format(Locale.US, "%.1fm", dist);
        ctx.drawText(mc.textRenderer, distStr, width - mc.textRenderer.getWidth(distStr) - 7, 5, 0xFF9CA3AF, false);

        // HP Bar
        int barX = 7;
        int barY = 18;
        int barW = width - 14;
        int barH = 5;
        float pct = Math.max(0.0f, Math.min(1.0f, hp / maxHp));
        ctx.fill(barX, barY, barX + barW, barY + barH, 0xFF252834);
        int hpColor = pct > 0.5f ? 0xFF34D399 : (pct > 0.25f ? 0xFFF59E0B : 0xFFEF4444);
        ctx.fill(barX, barY, barX + Math.round(barW * pct), barY + barH, hpColor);

        String hpText = String.format(Locale.US, "%.1f / %.0f HP", hp, maxHp);
        ctx.drawText(mc.textRenderer, hpText, 7, 25, 0xFF9CA3AF, false);
    }
}
