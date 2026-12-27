package com.talenclient.gui;

import com.talenclient.TalenClient;
import com.talenclient.module.HudModule;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class HudEditorScreen extends Screen {
    private static final int SIDE_W = 166;
    private static final int[] COLOR_CYCLE = {
            0x34D399, // Emerald
            0x38BDF8, // Sky Blue
            0xE05A2B, // Ember Orange
            0xF472B6, // Sakura Pink
            0xA855F7, // Violet
            0xFACC15, // Gold
            0xEF4444, // Crimson
            0x2DD4BF, // Teal
            0x818CF8, // Indigo
            0xF2F2F2  // White
    };

    private final Screen parent;
    private HudModule draggingModule = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    private boolean snappedX = false;
    private boolean snappedY = false;
    private double sideScroll = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("TalenClient HUD Editor"));
        this.parent = parent;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        TalenClient.getInstance().saveConfig();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x44080A10);

        int playW = this.width - SIDE_W;
        int midX = playW / 2;
        int midY = this.height / 2;
        if (draggingModule != null) {
            if (snappedX) ctx.fill(midX, 0, midX + 1, this.height, 0xAAE05A2B);
            if (snappedY) ctx.fill(0, midY, playW, midY + 1, 0xAAE05A2B);
        }

        // Compact top-left hint pill
        String hint = "Surukle: Tasi  |  Tekerlek: Boyut  |  Sag Panel: Renk & Ac/Kapa";
        int hintW = textRenderer.getWidth(hint) + 14;
        RenderUtil.drawFeatherBox(ctx, 8, this.height - 26, hintW, 18, RenderUtil.BG_DARK, RenderUtil.BORDER_SUBTLE);
        ctx.drawText(textRenderer, hint, 15, this.height - 21, RenderUtil.TEXT_SECONDARY, false);

        // Render all enabled HUD widgets on canvas
        List<HudModule> huds = TalenClient.getInstance().getModuleManager().getHudModules();
        for (HudModule hud : huds) {
            if (!hud.isEnabled()) continue;
            hud.renderWrapper(ctx, delta, true);

            int bx = (int) hud.getX() - 2;
            int by = (int) hud.getY() - 2;
            int bw = (int) Math.ceil(hud.getScaledWidth()) + 4;
            int bh = (int) Math.ceil(hud.getScaledHeight()) + 4;

            boolean isSelected = (hud == draggingModule);
            boolean isHovered = mouseX < playW && hud.isHovered(mouseX, mouseY);
            int hudCol = 0xFF000000 | hud.getTextColor();
            int border = isSelected ? hudCol : (isHovered ? 0xDDFFFFFF : (0x66 << 24 | hud.getTextColor()));
            RenderUtil.drawFeatherBox(ctx, bx, by, bw, bh, isSelected ? 0x22FFFFFF : 0x00000000, border);

            if (isHovered || isSelected) {
                String tag = hud.getName() + String.format(" (%.1fx)", hud.getScale());
                int tw = textRenderer.getWidth(tag);
                int tagY = Math.max(2, by - 12);
                ctx.fill(bx, tagY - 1, bx + tw + 6, tagY + 10, 0xDD101218);
                ctx.drawText(textRenderer, tag, bx + 3, tagY + 1, hudCol, false);
            }
        }

        // Sleek Docked RIGHT-SIDE HUD Menu Panel
        renderSideHudPanel(ctx, huds, mouseX, mouseY);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSideHudPanel(DrawContext ctx, List<HudModule> huds, int mouseX, int mouseY) {
        int px = this.width - SIDE_W;
        RenderUtil.drawRoundedPanel(ctx, px, 0, SIDE_W, this.height, 0xEE0D0F14, RenderUtil.BORDER_SUBTLE);
        ctx.fill(px, 0, px + 2, this.height, RenderUtil.ACCENT);

        // Header
        ctx.drawText(textRenderer, "HUD MENUSU", px + 10, 10, RenderUtil.ACCENT, true);
        ctx.drawText(textRenderer, "Renk kutusuna tikla!", px + 10, 22, RenderUtil.TEXT_SECONDARY, false);
        ctx.fill(px + 8, 34, this.width - 8, 35, RenderUtil.BORDER_SUBTLE);

        // Scrollable list area
        int listTop = 40;
        int listBottom = this.height - 62;
        int listH = Math.max(40, listBottom - listTop);
        int rowH = 24;
        int totalH = huds.size() * rowH;
        sideScroll = Math.max(0, Math.min(sideScroll, Math.max(0, totalH - listH)));

        ctx.enableScissor(px + 4, listTop, this.width - 4, listBottom);
        int y = listTop - (int) sideScroll;
        for (HudModule hud : huds) {
            if (y + rowH >= listTop - 4 && y <= listBottom + 4) {
                boolean hover = isInside(mouseX, mouseY, px + 8, y, SIDE_W - 16, 20);
                int col = hud.chroma.getValue() ? RenderUtil.getChromaColor(0) : (0xFF000000 | hud.getTextColor());
                int border = hud.isEnabled() ? ((0x88 << 24) | (col & 0xFFFFFF)) : RenderUtil.BORDER_SUBTLE;
                RenderUtil.drawFeatherBox(ctx, px + 8, y, SIDE_W - 16, 20,
                        hover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, border);

                // Clickable Color Swatch (cycles colors + RGB Chroma!)
                int swX = px + 12;
                int swY = y + 4;
                ctx.fill(swX, swY, swX + 12, swY + 12, col);
                if (hud.chroma.getValue()) {
                    ctx.drawText(textRenderer, "R", swX + 3, swY + 2, 0xFF000000, false);
                }

                // HUD Name in its own color
                String shortName = textRenderer.trimToWidth(hud.getName(), SIDE_W - 66);
                ctx.drawText(textRenderer, shortName, px + 28, y + 6, hud.isEnabled() ? col : RenderUtil.TEXT_SECONDARY, false);

                // ON/OFF Pill
                int pillW = 26;
                int pillX = this.width - 12 - pillW;
                int pillBg = hud.isEnabled() ? 0x4434D399 : 0x22FFFFFF;
                RenderUtil.drawFeatherBox(ctx, pillX, y + 4, pillW, 12, pillBg, hud.isEnabled() ? 0xFF34D399 : RenderUtil.BORDER_SUBTLE);
                String st = hud.isEnabled() ? "ON" : "OFF";
                ctx.drawText(textRenderer, st, pillX + (pillW - textRenderer.getWidth(st)) / 2, y + 6,
                        hud.isEnabled() ? 0xFF34D399 : RenderUtil.TEXT_SECONDARY, false);
            }
            y += rowH;
        }
        ctx.disableScissor();

        // Bottom Actions inside Side Panel
        int by1 = this.height - 54;
        int by2 = this.height - 28;
        int halfW = (SIDE_W - 22) / 2;
        drawBtn(ctx, px + 8, by1, halfW, 20, "Mod Menu", false, mouseX, mouseY);
        drawBtn(ctx, px + 14 + halfW, by1, halfW, 20, "Sifirla", false, mouseX, mouseY);
        drawBtn(ctx, px + 8, by2, SIDE_W - 16, 20, "Kaydet & Cik", true, mouseX, mouseY);
    }

    private void drawBtn(DrawContext ctx, int x, int y, int w, int h, String label, boolean primary, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
        int bg = primary
                ? (hovered ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT)
                : (hovered ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD);
        RenderUtil.drawFeatherBox(ctx, x, y, w, h, bg, RenderUtil.BORDER_SUBTLE);
        int lw = textRenderer.getWidth(label);
        ctx.drawText(textRenderer, label, x + (w - lw) / 2, y + 6, RenderUtil.TEXT_PRIMARY, primary);
    }

    private void cycleHudColor(HudModule hud) {
        if (hud.chroma.getValue()) {
            hud.chroma.setValue(false);
            hud.setTextColor(COLOR_CYCLE[0]);
            return;
        }
        int cur = hud.getTextColor();
        for (int i = 0; i < COLOR_CYCLE.length; i++) {
            if (COLOR_CYCLE[i] == cur) {
                if (i + 1 < COLOR_CYCLE.length) {
                    hud.setTextColor(COLOR_CYCLE[i + 1]);
                } else {
                    hud.chroma.setValue(true);
                }
                return;
            }
        }
        hud.setTextColor(COLOR_CYCLE[0]);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int px = this.width - SIDE_W;

        // Clicks inside Side Panel
        if (mouseX >= px) {
            int by1 = this.height - 54;
            int by2 = this.height - 28;
            int halfW = (SIDE_W - 22) / 2;
            if (isInside(mouseX, mouseY, px + 8, by1, halfW, 20)) {
                TalenClient.getInstance().saveConfig();
                if (this.client != null) this.client.setScreen(new ModMenuScreen());
                return true;
            }
            if (isInside(mouseX, mouseY, px + 14 + halfW, by1, halfW, 20)) {
                resetLayout();
                return true;
            }
            if (isInside(mouseX, mouseY, px + 8, by2, SIDE_W - 16, 20)) {
                close();
                return true;
            }

            int listTop = 40;
            int listBottom = this.height - 62;
            if (mouseY >= listTop && mouseY <= listBottom) {
                int y = listTop - (int) sideScroll;
                for (HudModule hud : TalenClient.getInstance().getModuleManager().getHudModules()) {
                    if (isInside(mouseX, mouseY, px + 8, y, SIDE_W - 16, 20)) {
                        // Click on color swatch -> cycle color / chroma
                        if (isInside(mouseX, mouseY, px + 10, y + 2, 16, 16)) {
                            cycleHudColor(hud);
                        } else {
                            hud.toggle();
                        }
                        TalenClient.getInstance().saveConfig();
                        return true;
                    }
                    y += 24;
                }
            }
            return true;
        }

        // Canvas drag selection
        List<HudModule> huds = TalenClient.getInstance().getModuleManager().getHudModules();
        for (int i = huds.size() - 1; i >= 0; i--) {
            HudModule hud = huds.get(i);
            if (hud.isEnabled() && hud.isHovered(mouseX, mouseY)) {
                this.draggingModule = hud;
                this.dragOffsetX = mouseX - hud.getX();
                this.dragOffsetY = mouseY - hud.getY();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingModule != null && button == 0) {
            int playW = this.width - SIDE_W;
            float newX = (float) (mouseX - dragOffsetX);
            float newY = (float) (mouseY - dragOffsetY);
            float w = draggingModule.getScaledWidth();
            float h = draggingModule.getScaledHeight();

            newX = Math.max(2, Math.min(playW - w - 2, newX));
            newY = Math.max(2, Math.min(this.height - h - 2, newY));

            float centerX = playW / 2.0f - w / 2.0f;
            float centerY = this.height / 2.0f - h / 2.0f;
            snappedX = Math.abs(newX - centerX) <= 5.0f;
            snappedY = Math.abs(newY - centerY) <= 5.0f;
            if (snappedX) newX = centerX;
            if (snappedY) newY = centerY;

            draggingModule.setX(newX);
            draggingModule.setY(newY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingModule != null) {
            draggingModule = null;
            snappedX = false;
            snappedY = false;
            TalenClient.getInstance().saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int px = this.width - SIDE_W;
        if (mouseX >= px) {
            sideScroll -= amount * 18;
            return true;
        }
        List<HudModule> huds = TalenClient.getInstance().getModuleManager().getHudModules();
        for (int i = huds.size() - 1; i >= 0; i--) {
            HudModule hud = huds.get(i);
            if (hud.isEnabled() && hud.isHovered(mouseX, mouseY)) {
                double next = hud.scale.getValue() + (amount > 0 ? 0.1 : -0.1);
                hud.scale.setValue(next);
                TalenClient.getInstance().saveConfig();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void resetLayout() {
        float y = 8;
        for (HudModule hud : TalenClient.getInstance().getModuleManager().getHudModules()) {
            hud.setX(8);
            hud.setY(y);
            hud.scale.setValue(1.0);
            hud.chroma.setValue(false);
            hud.setTextColor(HudModule.defaultColorForId(hud.getId()));
            y += 22;
        }
        TalenClient.getInstance().saveConfig();
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
