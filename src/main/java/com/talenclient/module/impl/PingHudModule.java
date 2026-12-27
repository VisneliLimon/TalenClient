package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingHudModule extends HudModule {
    public PingHudModule() {
        super("ping", "Ping Display", "Shows your current server latency in ms.", 8, 52, true);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int ping = 0;
        if (preview) {
            ping = 24;
        } else if (mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }
        drawTextHudBox(ctx, ping + " ms");
    }
}
