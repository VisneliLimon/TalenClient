package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawnModule extends Module {
    public AutoRespawnModule() {
        super("autorespawn", "Auto Respawn", "Instantly respawns when you die on PvP/BoxPvP servers without clicking Respawn.", Category.MOVEMENT, false);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.currentScreen instanceof DeathScreen) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
    }
}
