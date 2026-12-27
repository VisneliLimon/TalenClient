package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class ComboCounterHudModule extends HudModule {
    private int combo = 0;
    private int lastTargetId = -1;
    private long lastHitMs = 0L;

    public ComboCounterHudModule() {
        super("combo", "Combo Counter", "Displays your live consecutive PvP hit combo.", 8, 232, false);
    }

    public void onPlayerAttack(Entity target) {
        if (!(target instanceof LivingEntity)) return;
        long now = System.currentTimeMillis();
        if (target.getId() != lastTargetId || (now - lastHitMs) > 3500L) {
            combo = 1;
        } else if ((now - lastHitMs) > 250L) {
            combo++;
        }
        lastTargetId = target.getId();
        lastHitMs = now;
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.player.hurtTime > 0) {
            combo = 0;
        }
        if (combo > 0 && (System.currentTimeMillis() - lastHitMs) > 3500L) {
            combo = 0;
        }
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int val = preview ? 6 : combo;
        drawTextHudBox(ctx, val > 0 ? ("Combo: " + val) : "Combo: 0");
    }
}
