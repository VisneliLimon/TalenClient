package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class AutoGgModule extends Module {
    private long lastSentMs = 0L;

    public AutoGgModule() {
        super("autogg", "AutoGG", "Automatically sends 'gg' when a match ends.", Category.MOVEMENT, false);
    }

    public void onChatMessage(String plainText) {
        if (!isEnabled() || mc.player == null || mc.getNetworkHandler() == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSentMs < 10000L) return;

        String lower = plainText.toLowerCase();
        if (lower.contains("victory!") || lower.contains("game over") || lower.contains("kazandi")
                || lower.contains("mac bitti") || lower.contains("winner:")) {
            lastSentMs = now;
            mc.getNetworkHandler().sendChatMessage("gg");
        }
    }
}
