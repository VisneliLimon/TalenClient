package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Items;

import java.util.Locale;

public class CooldownHudModule extends HudModule {
    public CooldownHudModule() {
        super("cooldown", "Pearl Cooldown HUD", "Shows live Ender Pearl, Chorus Fruit, and Shield cooldown timers.", 165, 52, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        if (preview) {
            drawTextHudBox(ctx, "Pearl Bekleme: 0.7s");
            return;
        }
        if (mc.player == null) return;
        float pearl = mc.player.getItemCooldownManager().getCooldownProgress(Items.ENDER_PEARL, tickDelta);
        float chorus = mc.player.getItemCooldownManager().getCooldownProgress(Items.CHORUS_FRUIT, tickDelta);
        float shield = mc.player.getItemCooldownManager().getCooldownProgress(Items.SHIELD, tickDelta);

        if (pearl > 0.01f) {
            drawTextHudBox(ctx, String.format(Locale.ROOT, "Pearl: %.1fs", pearl * 1.0f));
        } else if (shield > 0.01f) {
            drawTextHudBox(ctx, String.format(Locale.ROOT, "Kalkan: %.1fs", shield * 5.0f));
        } else if (chorus > 0.01f) {
            drawTextHudBox(ctx, String.format(Locale.ROOT, "Chorus: %.1fs", chorus * 1.0f));
        }
    }
}
