package com.talenclient.module.impl;

import com.talenclient.TalenClient;
import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;

public class WalletHudModule extends HudModule {
    public WalletHudModule() {
        super("wallet", "Bakiye HUD", "Displays your live TalenClient store wallet balance.", 8, 212, true);
    }

    @Override
    public void onTick() {
        if (TalenClient.getInstance() != null && TalenClient.getInstance().getCosmeticManager() != null) {
            TalenClient.getInstance().getCosmeticManager().refreshWalletAndOwnedAsync(false);
        }
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int bal = preview ? 500 : (TalenClient.getInstance() != null
                ? TalenClient.getInstance().getCosmeticManager().getWalletBalanceTry()
                : 0);
        drawTextHudBox(ctx, "Bakiye: " + bal + " TL");
    }
}
