package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

public class ReachDisplayHudModule extends HudModule {
    private double lastReach = 0.0;
    private long lastHitMs = 0L;

    public ReachDisplayHudModule() {
        super("reach", "Reach Display", "Shows the exact block distance of your last melee hit.", 8, 252, false);
    }

    public void onPlayerAttack(Entity target) {
        if (mc.player == null || !(target instanceof LivingEntity)) return;
        Vec3d eye = mc.player.getEyePos();
        Vec3d closest = new Vec3d(
                Math.max(target.getBoundingBox().minX, Math.min(eye.x, target.getBoundingBox().maxX)),
                Math.max(target.getBoundingBox().minY, Math.min(eye.y, target.getBoundingBox().maxY)),
                Math.max(target.getBoundingBox().minZ, Math.min(eye.z, target.getBoundingBox().maxZ))
        );
        lastReach = eye.distanceTo(closest);
        lastHitMs = System.currentTimeMillis();
    }

    @Override
    public void onTick() {
        if (lastReach > 0 && (System.currentTimeMillis() - lastHitMs) > 4000L) {
            lastReach = 0.0;
        }
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        double val = preview ? 2.86 : lastReach;
        drawTextHudBox(ctx, String.format(Locale.ROOT, "%.2f blok", val));
    }
}
