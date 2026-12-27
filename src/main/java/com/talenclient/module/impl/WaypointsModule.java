package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class WaypointsModule extends HudModule {
    public static class Waypoint {
        public final String name;
        public final int x, y, z;

        public Waypoint(String name, int x, int y, int z) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private final List<Waypoint> waypoints = new ArrayList<>();
    private int activeIndex = 0;

    public WaypointsModule() {
        super("waypoints", "Waypoints (B)", "Press B to save a waypoint and see live distance + direction arrow on HUD.", 165, 30, false);
    }

    public void addCurrentWaypoint() {
        if (mc.player == null) return;
        int x = mc.player.getBlockX();
        int y = mc.player.getBlockY();
        int z = mc.player.getBlockZ();
        String name = "Nokta #" + (waypoints.size() + 1);
        waypoints.add(new Waypoint(name, x, y, z));
        activeIndex = waypoints.size() - 1;
        if (!isEnabled()) setEnabled(true);
    }

    public void clearWaypoints() {
        waypoints.clear();
        activeIndex = 0;
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        if (preview) {
            drawTextHudBox(ctx, "▲ VIP Maden • 42m (B: Ekle)");
            return;
        }
        if (waypoints.isEmpty() || mc.player == null) {
            drawTextHudBox(ctx, "Waypoint Yok (B: Kaydet)");
            return;
        }
        if (activeIndex >= waypoints.size()) activeIndex = waypoints.size() - 1;
        Waypoint wp = waypoints.get(activeIndex);
        double dx = wp.x + 0.5 - mc.player.getX();
        double dz = wp.z + 0.5 - mc.player.getZ();
        int dist = (int) Math.round(Math.hypot(dx, dz));

        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double rel = ((targetYaw - mc.player.getYaw()) % 360.0 + 540.0) % 360.0 - 180.0;
        String arrow;
        if (rel >= -22.5 && rel < 22.5) arrow = "↑";
        else if (rel >= 22.5 && rel < 67.5) arrow = "↗";
        else if (rel >= 67.5 && rel < 112.5) arrow = "→";
        else if (rel >= 112.5 && rel < 157.5) arrow = "↘";
        else if (rel >= 157.5 || rel < -157.5) arrow = "↓";
        else if (rel >= -157.5 && rel < -112.5) arrow = "↙";
        else if (rel >= -112.5 && rel < -67.5) arrow = "←";
        else arrow = "↖";

        drawTextHudBox(ctx, arrow + " " + wp.name + " • " + dist + "m [" + wp.x + ", " + wp.z + "]");
    }
}
