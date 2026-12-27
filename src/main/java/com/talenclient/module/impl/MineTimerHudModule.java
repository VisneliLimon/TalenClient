package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.module.Setting;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;

import java.time.Instant;
import java.util.Locale;

public class MineTimerHudModule extends HudModule {
    // Verified Bruhhbox VIP mine reset anchor: 2026-12-22 13:54:44 +03:00 (10:54:44 UTC), repeating every 5 minutes
    private static final long BRUHHBOX_ANCHOR_MS = Instant.parse("2026-12-22T10:54:44Z").toEpochMilli();

    public final Setting.NumberSetting intervalMinutes;
    public final Setting.NumberSetting alertSeconds;
    public final Setting.BooleanSetting soundAlert;

    private long nextResetMs = 0L;
    private int lastChimedSec = -1;

    public MineTimerHudModule() {
        super("minetimer", "VIP Maden Sayaci", "BruhhBox VIP maden yenilenme geri sayimi (5 dk dongu + son 10 saniye ust uyarisi, M ile manuel senkron).", 165, 8, true);
        this.intervalMinutes = addSetting(new Setting.NumberSetting("interval_min", "Yenilenme (Dakika)", 5.0, 1.0, 60.0, 1.0));
        this.alertSeconds = addSetting(new Setting.NumberSetting("alert_sec", "Uyari (Son Saniye)", 10.0, 5.0, 30.0, 1.0));
        this.soundAlert = addSetting(new Setting.BooleanSetting("sound", "Sesli Uyari", true));
        syncToBruhhboxCycle();
    }

    public void syncToBruhhboxCycle() {
        long now = System.currentTimeMillis();
        long cycleMs = Math.max(60_000L, (long) (intervalMinutes.getValue() * 60_000.0));
        long elapsed = ((now - BRUHHBOX_ANCHOR_MS) % cycleMs + cycleMs) % cycleMs;
        this.nextResetMs = now + (cycleMs - elapsed);
        this.lastChimedSec = -1;
    }

    public void resetTimer() {
        long durationMs = (long) (intervalMinutes.getValue() * 60_000.0);
        this.nextResetMs = System.currentTimeMillis() + durationMs;
        this.lastChimedSec = -1;
    }

    public void onChatMessage(String raw) {
        if (!isEnabled() || raw == null) return;
        String lower = raw.toLowerCase(Locale.ROOT);
        boolean mentionsMine = lower.contains("vip") || lower.contains("maden") || lower.contains("mine");
        boolean mentionsReset = lower.contains("yenilendi") || lower.contains("reset") || lower.contains("refill") || lower.contains("doldu");
        if (mentionsMine && mentionsReset) {
            resetTimer();
        }
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        long durationMs = Math.max(60_000L, (long) (intervalMinutes.getValue() * 60_000.0));
        if (nextResetMs <= 0L) {
            nextResetMs = now + durationMs;
        }
        long remainingMs = nextResetMs - now;
        if (remainingMs <= 0L) {
            // Auto-loop for next cycle
            nextResetMs = now + durationMs;
            lastChimedSec = -1;
            return;
        }
        int remSec = (int) Math.ceil(remainingMs / 1000.0);
        int warnSec = (int) Math.round(alertSeconds.getValue());
        if (soundAlert.getValue() && mc.player != null && remSec <= warnSec) {
            if ((remSec == warnSec || remSec <= 3) && remSec != lastChimedSec) {
                lastChimedSec = remSec;
                mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, remSec <= 3 ? 1.45f : 1.1f);
            }
        }
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        long now = System.currentTimeMillis();
        int remSec = preview ? 9 : Math.max(0, (int) Math.ceil((nextResetMs - now) / 1000.0));
        int warnSec = (int) Math.round(alertSeconds.getValue());
        int mins = remSec / 60;
        int secs = remSec % 60;

        String label = String.format(Locale.ROOT, "VIP Maden: %02d:%02d", mins, secs);
        drawTextHudBox(ctx, label);

        // Big crisp top-center alert banner during the last N seconds (default: last 10 seconds!)
        if (!preview && remSec > 0 && remSec <= warnSec && mc.getWindow() != null) {
            int sw = mc.getWindow().getScaledWidth();
            String alertTxt = "⚠ VIP MADENE SON " + remSec + " SANIYE! ⚠";
            int tw = mc.textRenderer.getWidth(alertTxt);
            int padX = 12;
            int boxW = tw + padX * 2;
            int boxH = 22;
            int bx = (sw - boxW) / 2;
            int by = 14;

            boolean pulse = (System.currentTimeMillis() / 250) % 2 == 0;
            int bg = pulse ? 0xCC991B1B : 0xCC18100C;
            int border = pulse ? 0xFFFACC15 : 0xFFE05A2B;
            RenderUtil.drawRoundedPanel(ctx, bx, by, boxW, boxH, bg, border);
            ctx.drawText(mc.textRenderer, alertTxt, bx + padX, by + 7, pulse ? 0xFFFEF08A : 0xFFFFFFFF, true);
        }
    }
}
