package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

public class ServerIpHudModule extends HudModule {
    public ServerIpHudModule() {
        super("serverip", "Server IP", "Displays the address of the connected server.", 80, 74, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        String ip = "hazebox.fit";
        if (!preview) {
            if (mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address != null) {
                ip = mc.getCurrentServerEntry().address;
            } else {
                ip = "Singleplayer";
            }
        }
        drawTextHudBox(ctx, ip);
    }
}
