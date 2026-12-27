package com.talenclient.gui;

import com.talenclient.TalenClient;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class TalenTitleScreen extends Screen {
    private static final Identifier LOGO_TEXTURE = new Identifier(TalenClient.MOD_ID, "icon.png");

    private int centerX;
    private int startY;
    private static final int BTN_W = 196;
    private static final int BTN_H = 26;
    private static final int GAP = 7;

    public TalenTitleScreen() {
        super(Text.literal("TalenClient"));
    }

    @Override
    protected void init() {
        super.init();
        this.centerX = this.width / 2;
        this.startY = Math.max(108, this.height / 2 - 20);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Clean matte obsidian gradient backdrop
        ctx.fillGradient(0, 0, this.width, this.height, 0xFF0A0B0E, 0xFF13151B);

        // Subtle ember horizon accent line at top
        ctx.fill(0, 0, this.width, 2, RenderUtil.ACCENT);

        // Center panel card behind menu
        int panelW = 248;
        int panelH = 236;
        int panelX = centerX - panelW / 2;
        int panelY = startY - 82;
        RenderUtil.drawRoundedPanel(ctx, panelX, panelY, panelW, panelH, 0xD90E0F12, RenderUtil.BORDER_SUBTLE);

        // Centered TalenClient Logo
        int logoSize = 44;
        ctx.drawTexture(LOGO_TEXTURE, centerX - logoSize / 2, panelY + 14, 0, 0, logoSize, logoSize, logoSize, logoSize);

        // Brand title & subtitle
        String brand = "TALENCLIENT";
        int bw = textRenderer.getWidth(brand);
        ctx.drawText(textRenderer, brand, centerX - bw / 2, panelY + 62, RenderUtil.TEXT_PRIMARY, true);

        String sub = "1.20.1 FABRIC";
        int sw = textRenderer.getWidth(sub);
        ctx.drawText(textRenderer, sub, centerX - sw / 2, panelY + 74, RenderUtil.ACCENT, false);

        // Main buttons
        int bx = centerX - BTN_W / 2;
        int y = startY + 12;

        drawMenuButton(ctx, bx, y, BTN_W, BTN_H, "Tek Oyunculu", true, mouseX, mouseY);
        y += BTN_H + GAP;

        drawMenuButton(ctx, bx, y, BTN_W, BTN_H, "Cok Oyunculu", false, mouseX, mouseY);
        y += BTN_H + GAP;

        drawMenuButton(ctx, bx, y, BTN_W, BTN_H, "TalenClient Modlari", false, mouseX, mouseY);
        y += BTN_H + GAP;

        int halfW = (BTN_W - GAP) / 2;
        drawMenuButton(ctx, bx, y, halfW, BTN_H, "Ayarlar", false, mouseX, mouseY);
        drawMenuButton(ctx, bx + halfW + GAP, y, BTN_W - halfW - GAP, BTN_H, "Cikis", false, mouseX, mouseY);

        // Footer watermarks
        ctx.drawText(textRenderer, "TalenClient v" + TalenClient.VERSION + "  •  Minecraft 1.20.1",
                10, this.height - 16, RenderUtil.TEXT_SECONDARY, false);

        if (this.client != null && this.client.getSession() != null) {
            String user = "Oyuncu: " + this.client.getSession().getUsername();
            int uw = textRenderer.getWidth(user);
            ctx.drawText(textRenderer, user, this.width - uw - 10, this.height - 16, RenderUtil.TEXT_SECONDARY, false);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawMenuButton(DrawContext ctx, int x, int y, int w, int h, String label, boolean primary, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
        int bg;
        int border;
        if (primary) {
            bg = hovered ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT;
            border = 0x55FFFFFF;
        } else {
            bg = hovered ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD;
            border = hovered ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
        }
        RenderUtil.drawFeatherBox(ctx, x, y, w, h, bg, border);

        int lw = textRenderer.getWidth(label);
        int tx = x + (w - lw) / 2;
        int ty = y + (h - textRenderer.fontHeight) / 2 + 1;
        ctx.drawText(textRenderer, label, tx, ty, RenderUtil.TEXT_PRIMARY, primary);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.client == null) return super.mouseClicked(mouseX, mouseY, button);

        int bx = centerX - BTN_W / 2;
        int y = startY + 12;

        // Tek Oyunculu
        if (isInside(mouseX, mouseY, bx, y, BTN_W, BTN_H)) {
            this.client.setScreen(new SelectWorldScreen(this));
            return true;
        }
        y += BTN_H + GAP;

        // Cok Oyunculu
        if (isInside(mouseX, mouseY, bx, y, BTN_W, BTN_H)) {
            this.client.setScreen(new MultiplayerScreen(this));
            return true;
        }
        y += BTN_H + GAP;

        // TalenClient Modlari
        if (isInside(mouseX, mouseY, bx, y, BTN_W, BTN_H)) {
            this.client.setScreen(new ModMenuScreen(this));
            return true;
        }
        y += BTN_H + GAP;

        // Ayarlar & Cikis
        int halfW = (BTN_W - GAP) / 2;
        if (isInside(mouseX, mouseY, bx, y, halfW, BTN_H)) {
            this.client.setScreen(new OptionsScreen(this, this.client.options));
            return true;
        }
        if (isInside(mouseX, mouseY, bx + halfW + GAP, y, BTN_W - halfW - GAP, BTN_H)) {
            this.client.scheduleStop();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
