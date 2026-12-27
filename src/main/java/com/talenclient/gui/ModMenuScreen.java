package com.talenclient.gui;

import com.talenclient.TalenClient;
import com.talenclient.cosmetics.CosmeticManager;
import com.talenclient.module.Category;
import com.talenclient.module.HudModule;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;
import com.talenclient.util.LangManager;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModMenuScreen extends Screen {
    private static final Identifier LOGO_TEXTURE = new Identifier(TalenClient.MOD_ID, "icon.png");
    private static final int[] COLOR_PRESETS = {
            0xF2F2F2, // Clean White
            0xE05A2B, // Talen Ember
            0xD97706, // Warm Amber
            0x94A3B8, // Cool Slate
            0x38BDF8, // Ice Blue
            0x34D399  // Matte Sage
    };

    private final Screen parent;
    private Category selectedCategory = Category.ALL;
    private Module editingModule = null;
    private Setting.NumberSetting draggingSlider = null;
    private int sliderX, sliderW;

    private String searchQuery = "";
    private boolean searchFocused = false;
    private String newProfileName = "";
    private boolean profileInputFocused = false;
    private String newFriendName = "";
    private boolean friendInputFocused = false;
    private String configNotice = "";
    private double scrollOffset = 0;
    private double settingsScrollOffset = 0;

    private int winX, winY, winW, winH;
    private static final int SIDEBAR_W = 118;
    private static final int HEADER_H = 38;

    public ModMenuScreen() {
        this(null);
    }

    public ModMenuScreen(Screen parent) {
        super(Text.literal("TalenClient Mod Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.winW = Math.min(490, this.width - 32);
        this.winH = Math.min(310, this.height - 32);
        this.winX = (this.width - this.winW) / 2;
        this.winY = (this.height - this.winH) / 2;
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
        } else {
            super.close();
        }
    }

    private List<Module> getFilteredModules() {
        List<Module> all = TalenClient.getInstance().getModuleManager().getModules();
        List<Module> result = new ArrayList<>();
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        for (Module m : all) {
            if (selectedCategory != Category.ALL && m.getCategory() != selectedCategory) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean matchName = m.getName().toLowerCase(Locale.ROOT).contains(q);
                boolean matchDesc = m.getDescription().toLowerCase(Locale.ROOT).contains(q);
                if (!matchName && !matchDesc) continue;
            }
            result.add(m);
        }
        return result;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Soft dark backdrop
        ctx.fill(0, 0, this.width, this.height, 0x7705070B);

        // Main Window
        RenderUtil.drawRoundedPanel(ctx, winX, winY, winW, winH, RenderUtil.BG_DARK, RenderUtil.BORDER_SUBTLE);

        // Sidebar
        RenderUtil.drawRoundedPanel(ctx, winX, winY, SIDEBAR_W, winH, RenderUtil.BG_SIDEBAR, RenderUtil.BORDER_SUBTLE);
        renderSidebar(ctx, mouseX, mouseY);

        // Header
        renderHeader(ctx, mouseX, mouseY);

        // Main Content
        int contentX = winX + SIDEBAR_W + 10;
        int contentY = winY + HEADER_H + 6;
        int contentW = winW - SIDEBAR_W - 20;
        int contentH = winH - HEADER_H - 14;

        ctx.enableScissor(contentX - 2, contentY - 2, contentX + contentW + 2, contentY + contentH + 2);
        if (editingModule != null) {
            renderModuleSettings(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        } else if (selectedCategory == Category.STORE) {
            renderStoreTab(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        } else if (selectedCategory == Category.FRIENDS) {
            renderFriendsTab(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        } else if (selectedCategory == Category.CONFIGS) {
            renderConfigsTab(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        } else {
            renderModuleGrid(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        }
        ctx.disableScissor();

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSidebar(DrawContext ctx, int mouseX, int mouseY) {
        // Brand Logo & Title
        ctx.drawTexture(LOGO_TEXTURE, winX + 10, winY + 10, 0, 0, 22, 22, 22, 22);
        ctx.drawText(textRenderer, "TALEN", winX + 37, winY + 12, RenderUtil.TEXT_PRIMARY, true);
        boolean isPlus = TalenClient.getInstance().getCosmeticManager().hasTalenPlus();
        ctx.drawText(textRenderer, isPlus ? "PLUS+" : "CLIENT", winX + 66, winY + 12, isPlus ? 0xFFF59E0B : RenderUtil.ACCENT, true);
        ctx.drawText(textRenderer, "v" + TalenClient.VERSION + (isPlus ? " PRO" : ""), winX + 37, winY + 23, isPlus ? 0xFFF59E0B : RenderUtil.TEXT_SECONDARY, false);

        // Category Buttons
        int catY = winY + 46;
        for (Category cat : Category.values()) {
            int bx = winX + 8;
            int bw = SIDEBAR_W - 16;
            int bh = 22;
            boolean active = (editingModule == null && selectedCategory == cat);
            boolean hovered = isInside(mouseX, mouseY, bx, catY, bw, bh);

            int catColor = switch (cat) {
                case ALL -> 0xFFE05A2B;
                case HUD -> 0xFF38BDF8;
                case RENDER -> 0xFFA855F7;
                case MOVEMENT -> 0xFF34D399;
                case STORE -> 0xFFFACC15;
                case FRIENDS -> 0xFFF472B6;
                case CONFIGS -> 0xFF818CF8;
            };
            int bg = active ? ((0x2E << 24) | (catColor & 0xFFFFFF)) : (hovered ? 0x14FFFFFF : 0x00000000);
            int border = active ? catColor : 0;
            if (bg != 0 || border != 0) {
                RenderUtil.drawFeatherBox(ctx, bx, catY, bw, bh, bg, border);
            }
            // Colored category dot
            ctx.fill(bx + 6, catY + 8, bx + 11, catY + 13, catColor);
            int color = active ? catColor : (hovered ? RenderUtil.TEXT_PRIMARY : RenderUtil.TEXT_SECONDARY);
            ctx.drawText(textRenderer, cat.getDisplayName(), bx + 16, catY + 7, color, active);
            catY += bh + 4;
        }

        // Bottom "Edit HUD" CTA Button
        int hudBtnX = winX + 10;
        int hudBtnW = SIDEBAR_W - 20;
        int hudBtnH = 24;
        int hudBtnY = winY + winH - hudBtnH - 10;
        boolean hudHovered = isInside(mouseX, mouseY, hudBtnX, hudBtnY, hudBtnW, hudBtnH);
        RenderUtil.drawFeatherBox(ctx, hudBtnX, hudBtnY, hudBtnW, hudBtnH,
                hudHovered ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT, 0x44FFFFFF);
        String hudLabel = LangManager.t("HUD Duzenle", "Edit HUD");
        int lw = textRenderer.getWidth(hudLabel);
        ctx.drawText(textRenderer, hudLabel, hudBtnX + (hudBtnW - lw) / 2, hudBtnY + 8, 0xFFFFFFFF, true);
    }

    private void renderHeader(DrawContext ctx, int mouseX, int mouseY) {
        int hx = winX + SIDEBAR_W + 10;
        int hy = winY + 10;

        if (editingModule != null) {
            // Back button
            int backW = 60;
            int backH = 20;
            boolean hovered = isInside(mouseX, mouseY, hx, hy, backW, backH);
            RenderUtil.drawFeatherBox(ctx, hx, hy, backW, backH,
                    hovered ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
            ctx.drawText(textRenderer, LangManager.t("< Geri", "< Back"), hx + 12, hy + 6, RenderUtil.TEXT_PRIMARY, false);

            ctx.drawText(textRenderer, editingModule.getName() + LangManager.t(" Ayarlari", " Settings"),
                    hx + backW + 12, hy + 6, RenderUtil.TEXT_PRIMARY, true);
        } else if (selectedCategory == Category.STORE) {
            int bal = TalenClient.getInstance().getCosmeticManager().getWalletBalanceTry();
            ctx.drawText(textRenderer, LangManager.t("Magaza  •  Bakiye: ", "Store  •  Balance: ") + bal + " TL", hx, hy + 6, RenderUtil.TEXT_PRIMARY, true);
        } else if (selectedCategory == Category.CONFIGS) {
            ctx.drawText(textRenderer, LangManager.t("Config & Profil Yoneticisi", "Config & Profile Manager"), hx, hy + 6, RenderUtil.TEXT_PRIMARY, true);
        } else {
            // Search Box
            int searchW = 190;
            int searchH = 20;
            int border = searchFocused ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
            RenderUtil.drawFeatherBox(ctx, hx, hy, searchW, searchH, RenderUtil.BG_CARD, border);
            String ph = LangManager.t("Modul ara...", "Search mods...");
            String display = searchQuery.isEmpty() && !searchFocused ? ph : searchQuery + (searchFocused && (System.currentTimeMillis() / 500 % 2 == 0) ? "_" : "");
            int color = searchQuery.isEmpty() && !searchFocused ? RenderUtil.TEXT_SECONDARY : RenderUtil.TEXT_PRIMARY;
            ctx.drawText(textRenderer, display, hx + 7, hy + 6, color, false);
        }

        // TR / EN Language Toggle Button
        int langW = 28;
        int langX = winX + winW - 64;
        boolean langHover = isInside(mouseX, mouseY, langX, hy, langW, 20);
        RenderUtil.drawFeatherBox(ctx, langX, hy, langW, 20,
                langHover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
        String langTxt = LangManager.isEn() ? "TR" : "EN";
        ctx.drawText(textRenderer, langTxt, langX + (langW - textRenderer.getWidth(langTxt)) / 2, hy + 6, RenderUtil.ACCENT, true);

        // Close button (X)
        int closeSize = 20;
        int closeX = winX + winW - closeSize - 10;
        int closeY = hy;
        boolean closeHover = isInside(mouseX, mouseY, closeX, closeY, closeSize, closeSize);
        RenderUtil.drawFeatherBox(ctx, closeX, closeY, closeSize, closeSize,
                closeHover ? RenderUtil.ACCENT : RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
        ctx.drawText(textRenderer, "X", closeX + 7, closeY + 6, RenderUtil.TEXT_PRIMARY, false);

        // Divider line
        ctx.fill(winX + SIDEBAR_W + 1, winY + HEADER_H - 1, winX + winW - 1, winY + HEADER_H, 0x22FFFFFF);
    }

    private void renderStoreTab(DrawContext ctx, int areaX, int areaY, int areaW, int areaH, int mouseX, int mouseY) {
        CosmeticManager cm = TalenClient.getInstance().getCosmeticManager();
        cm.refreshWalletAndOwnedAsync(false);
        List<CosmeticManager.CosmeticItem> items = cm.getCatalog();

        String msg = cm.getLastStoreMessage();
        int extraTop = (msg != null && !msg.isEmpty()) ? 16 : 0;

        int y = areaY + 4 - (int) scrollOffset;
        int totalH = items.size() * 40 + 8 + extraTop;
        double maxScroll = Math.max(0, totalH - areaH);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        if (extraTop > 0) {
            ctx.drawText(textRenderer, textRenderer.trimToWidth(msg, areaW - 8), areaX + 2, y, RenderUtil.ACCENT, false);
            y += 16;
        }

        for (CosmeticManager.CosmeticItem item : items) {
            boolean owned = cm.isOwned(item.id);
            boolean isAura = item.id.startsWith("aura_");
            boolean isHat = item.id.startsWith("hat_");
            boolean isPet = item.id.startsWith("pet_");
            boolean isWing = item.id.startsWith("wing_");
            boolean isSpecial = isAura || isHat || isPet || isWing;
            boolean specialOn = (isAura && item.id.equals(cm.getEquippedAura()))
                    || (isHat && item.id.equals(cm.getEquippedHat()))
                    || (isPet && item.id.equals(cm.getEquippedPet()))
                    || (isWing && item.id.equals(cm.getEquippedWings()));
            boolean capeOn = !isSpecial && item.id.equals(cm.getEquippedCape());
            boolean elytraOn = !isSpecial && item.id.equals(cm.getEquippedElytra());
            boolean rowHover = isInside(mouseX, mouseY, areaX, y, areaW, 34);

            int border = (capeOn || elytraOn || specialOn) ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
            RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 34,
                    rowHover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, border);

            // Mini color swatch & category symbol preview
            RenderUtil.drawFeatherBox(ctx, areaX + 8, y + 6, 22, 22, 0xFF000000 | item.primaryRgb, 0xFF000000 | item.accentRgb);
            if (isSpecial) {
                String sym = isHat ? "◎" : (isAura ? "●" : (isWing ? "✦" : "★"));
                ctx.drawText(textRenderer, sym, areaX + 19 - textRenderer.getWidth(sym) / 2, y + 13, 0xFF000000 | item.accentRgb, true);
            } else {
                ctx.fill(areaX + 12, y + 10, areaX + 26, y + 14, 0xFF000000 | item.accentRgb);
                ctx.fill(areaX + 14, y + 18, areaX + 24, y + 21, 0xFF000000 | item.trimRgb);
            }

            // Small live color dot right next to the item name
            ctx.fill(areaX + 38, y + 8, areaX + 44, y + 14, 0xFF000000 | item.accentRgb);
            ctx.drawText(textRenderer, item.name, areaX + 49, y + 7, RenderUtil.TEXT_PRIMARY, true);
            String subTxt = item.tag + "  •  " + (owned ? "Sahipsin" : item.priceLabel);
            ctx.drawText(textRenderer, subTxt, areaX + 38, y + 20, owned ? 0xFF34D399 : RenderUtil.TEXT_SECONDARY, false);

            int btnW = 58;
            if (owned) {
                if (isSpecial) {
                    int eqW = 80;
                    int eqX = areaX + areaW - eqW - 8;
                    boolean eqHover = isInside(mouseX, mouseY, eqX, y + 8, eqW, 18);
                    RenderUtil.drawFeatherBox(ctx, eqX, y + 8, eqW, 18,
                            specialOn ? RenderUtil.ACCENT : (eqHover ? 0x33FFFFFF : 0x1AFFFFFF),
                            specialOn ? 0x55FFFFFF : RenderUtil.BORDER_SUBTLE);
                    String lbl = specialOn ? "Takili ✓" : "Kusan";
                    ctx.drawText(textRenderer, lbl, eqX + (eqW - textRenderer.getWidth(lbl)) / 2, y + 13, RenderUtil.TEXT_PRIMARY, specialOn);
                } else {
                    int capeX = areaX + areaW - (btnW * 2) - 14;
                    boolean capeHover = isInside(mouseX, mouseY, capeX, y + 8, btnW, 18);
                    RenderUtil.drawFeatherBox(ctx, capeX, y + 8, btnW, 18,
                            capeOn ? RenderUtil.ACCENT : (capeHover ? 0x33FFFFFF : 0x1AFFFFFF),
                            capeOn ? 0x55FFFFFF : RenderUtil.BORDER_SUBTLE);
                    String cLbl = capeOn ? "Pelerin ✓" : "Pelerin";
                    ctx.drawText(textRenderer, cLbl, capeX + (btnW - textRenderer.getWidth(cLbl)) / 2, y + 13, RenderUtil.TEXT_PRIMARY, capeOn);

                    int elytraX = areaX + areaW - btnW - 8;
                    boolean elytraHover = isInside(mouseX, mouseY, elytraX, y + 8, btnW, 18);
                    RenderUtil.drawFeatherBox(ctx, elytraX, y + 8, btnW, 18,
                            elytraOn ? RenderUtil.ACCENT : (elytraHover ? 0x33FFFFFF : 0x1AFFFFFF),
                            elytraOn ? 0x55FFFFFF : RenderUtil.BORDER_SUBTLE);
                    String eLbl = elytraOn ? "Elytra ✓" : "Elytra";
                    ctx.drawText(textRenderer, eLbl, elytraX + (btnW - textRenderer.getWidth(eLbl)) / 2, y + 13, RenderUtil.TEXT_PRIMARY, elytraOn);
                }
            } else {
                // Buy with Site Balance button right inside the game!
                int buyW = 92;
                int buyX = areaX + areaW - buyW - 8;
                boolean buyHover = isInside(mouseX, mouseY, buyX, y + 8, buyW, 18);
                RenderUtil.drawFeatherBox(ctx, buyX, y + 8, buyW, 18,
                        buyHover ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT, 0x55FFFFFF);
                String bLbl = "Al (" + item.priceLabel + ")";
                ctx.drawText(textRenderer, bLbl, buyX + (buyW - textRenderer.getWidth(bLbl)) / 2, y + 13, 0xFFFFFFFF, true);
            }

            y += 40;
        }
    }

    private void renderFriendsTab(DrawContext ctx, int areaX, int areaY, int areaW, int areaH, int mouseX, int mouseY) {
        CosmeticManager cm = TalenClient.getInstance().getCosmeticManager();
        cm.refreshFriendsAsync(false);
        int y = areaY + 4;

        // Add Friend input bar
        int addBtnW = 68;
        int inputW = areaW - addBtnW - 8;
        int inputBorder = friendInputFocused ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
        RenderUtil.drawFeatherBox(ctx, areaX, y, inputW, 22, RenderUtil.BG_CARD, inputBorder);
        String disp = newFriendName.isEmpty() && !friendInputFocused
                ? "Arkadas kullanici adi yaz (ornek: keyzit9)..."
                : newFriendName + (friendInputFocused && (System.currentTimeMillis() / 500 % 2 == 0) ? "_" : "");
        int txtCol = newFriendName.isEmpty() && !friendInputFocused ? RenderUtil.TEXT_SECONDARY : RenderUtil.TEXT_PRIMARY;
        ctx.drawText(textRenderer, disp, areaX + 7, y + 7, txtCol, false);

        int addX = areaX + inputW + 8;
        boolean addHover = isInside(mouseX, mouseY, addX, y, addBtnW, 22);
        RenderUtil.drawFeatherBox(ctx, addX, y, addBtnW, 22,
                addHover ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT, 0x44FFFFFF);
        String addTxt = "Ekle";
        ctx.drawText(textRenderer, addTxt, addX + (addBtnW - textRenderer.getWidth(addTxt)) / 2, y + 7, 0xFFFFFFFF, true);

        y += 30;

        List<CosmeticManager.FriendEntry> friends = cm.getFriendsList();
        if (friends.isEmpty()) {
            ctx.drawText(textRenderer, "Henuz arkadas eklenmedi. Yukaridan TalenClient arkadasini ekle!", areaX + 4, y + 8, RenderUtil.TEXT_SECONDARY, false);
            return;
        }

        for (CosmeticManager.FriendEntry f : friends) {
            boolean rowHover = isInside(mouseX, mouseY, areaX, y, areaW, 30);
            int border = f.online ? 0xAA34D399 : RenderUtil.BORDER_SUBTLE;
            RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 30,
                    rowHover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, border);

            // Live online/offline dot
            ctx.fill(areaX + 9, y + 11, areaX + 15, y + 17, f.online ? 0xFF34D399 : 0xFF6B7280);
            ctx.drawText(textRenderer, f.username, areaX + 22, y + 6, RenderUtil.TEXT_PRIMARY, true);
            String sub = f.online ? ("Cevrimici • " + f.serverIp) : "Cevrimdisi";
            ctx.drawText(textRenderer, sub, areaX + 22, y + 18, f.online ? 0xFF34D399 : RenderUtil.TEXT_SECONDARY, false);

            int delX = areaX + areaW - 42;
            boolean delHover = isInside(mouseX, mouseY, delX, y + 6, 34, 18);
            RenderUtil.drawFeatherBox(ctx, delX, y + 6, 34, 18,
                    delHover ? 0xAAEF4444 : 0x22FFFFFF, RenderUtil.BORDER_SUBTLE);
            ctx.drawText(textRenderer, "Sil", delX + 11, y + 11, RenderUtil.TEXT_PRIMARY, false);
            y += 35;
        }
    }

    private void renderConfigsTab(DrawContext ctx, int areaX, int areaY, int areaW, int areaH, int mouseX, int mouseY) {
        int y = areaY + 4;

        // Save new config bar
        int saveBtnW = 68;
        int inputW = areaW - saveBtnW - 8;
        int inputBorder = profileInputFocused ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
        RenderUtil.drawFeatherBox(ctx, areaX, y, inputW, 22, RenderUtil.BG_CARD, inputBorder);
        String disp = newProfileName.isEmpty() && !profileInputFocused
                ? "Yeni config adi yaz (ornek: ArenaPvP)..."
                : newProfileName + (profileInputFocused && (System.currentTimeMillis() / 500 % 2 == 0) ? "_" : "");
        int txtCol = newProfileName.isEmpty() && !profileInputFocused ? RenderUtil.TEXT_SECONDARY : RenderUtil.TEXT_PRIMARY;
        ctx.drawText(textRenderer, disp, areaX + 7, y + 7, txtCol, false);

        int saveX = areaX + inputW + 8;
        boolean saveHover = isInside(mouseX, mouseY, saveX, y, saveBtnW, 22);
        RenderUtil.drawFeatherBox(ctx, saveX, y, saveBtnW, 22,
                saveHover ? RenderUtil.ACCENT_HOVER : RenderUtil.ACCENT, 0x44FFFFFF);
        String saveTxt = "Kaydet";
        ctx.drawText(textRenderer, saveTxt, saveX + (saveBtnW - textRenderer.getWidth(saveTxt)) / 2, y + 7, 0xFFFFFFFF, true);

        y += 28;

        if (!configNotice.isEmpty()) {
            ctx.drawText(textRenderer, configNotice, areaX + 2, y, RenderUtil.ACCENT, false);
            y += 14;
        }

        List<String> profiles = TalenClient.getInstance().getConfigManager().listProfiles();
        String active = TalenClient.getInstance().getConfigManager().getActiveProfile();

        for (String prof : profiles) {
            boolean isActive = prof.equalsIgnoreCase(active);
            boolean isBuiltIn = prof.equalsIgnoreCase("HazeBox_Elytra_PvP") || prof.equalsIgnoreCase("BruhhBox_Elytra_PvP") || prof.equalsIgnoreCase("Default");
            boolean rowHover = isInside(mouseX, mouseY, areaX, y, areaW, 30);

            int border = isActive ? RenderUtil.ACCENT : RenderUtil.BORDER_SUBTLE;
            RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 30,
                    rowHover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, border);

            String label = prof.replace('_', ' ');
            ctx.drawText(textRenderer, label, areaX + 10, y + 6, RenderUtil.TEXT_PRIMARY, true);
            String sub = prof.equalsIgnoreCase("HazeBox_Elytra_PvP")
                    ? "hazebox.fit Elytra PvP (FOV 100, Compact ViewModel, Armor HUD, Max FPS)"
                    : (prof.equalsIgnoreCase("BruhhBox_Elytra_PvP")
                        ? "bruhhbox.eu Elytra PvP + VIP Maden Sayaci (Son 10sn ust uyari, M senkron)"
                        : (isActive ? "Aktif profil" : "Kayitli profil"));
            ctx.drawText(textRenderer, textRenderer.trimToWidth(sub, areaW - 120), areaX + 10, y + 18, RenderUtil.TEXT_SECONDARY, false);

            // Load button
            int loadW = 48;
            int loadX = areaX + areaW - (isBuiltIn ? loadW + 8 : loadW + 46);
            boolean loadHover = isInside(mouseX, mouseY, loadX, y + 6, loadW, 18);
            RenderUtil.drawFeatherBox(ctx, loadX, y + 6, loadW, 18,
                    isActive ? 0x3334D399 : (loadHover ? RenderUtil.ACCENT : 0x22FFFFFF),
                    isActive ? 0xAA34D399 : RenderUtil.BORDER_SUBTLE);
            String loadLbl = isActive ? "Aktif" : "Yukle";
            ctx.drawText(textRenderer, loadLbl, loadX + (loadW - textRenderer.getWidth(loadLbl)) / 2, y + 11, RenderUtil.TEXT_PRIMARY, false);

            // Delete button for custom profiles
            if (!isBuiltIn) {
                int delX = areaX + areaW - 40;
                boolean delHover = isInside(mouseX, mouseY, delX, y + 6, 32, 18);
                RenderUtil.drawFeatherBox(ctx, delX, y + 6, 32, 18,
                        delHover ? 0xAAEF4444 : 0x22FFFFFF, RenderUtil.BORDER_SUBTLE);
                ctx.drawText(textRenderer, "Sil", delX + 10, y + 11, RenderUtil.TEXT_PRIMARY, false);
            }

            y += 35;
        }
    }

    private void renderModuleGrid(DrawContext ctx, int areaX, int areaY, int areaW, int areaH, int mouseX, int mouseY) {
        List<Module> list = getFilteredModules();
        int cols = 2;
        int gap = 8;
        int cardW = (areaW - gap) / cols;
        int cardH = 56;

        int rows = (int) Math.ceil(list.size() / (double) cols);
        int totalH = rows * (cardH + gap);
        double maxScroll = Math.max(0, totalH - areaH);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = areaX + col * (cardW + gap);
            int cy = areaY + row * (cardH + gap) - (int) scrollOffset;

            if (cy + cardH < areaY - 10 || cy > areaY + areaH + 10) continue;

            boolean cardHover = isInside(mouseX, mouseY, cx, cy, cardW, cardH);
            int accentCol = (mod instanceof HudModule hm)
                    ? (0xFF000000 | hm.getTextColor())
                    : (mod.getCategory() == Category.RENDER ? 0xFFA855F7
                    : (mod.getCategory() == Category.MOVEMENT ? 0xFF34D399 : 0xFFE05A2B));
            int border = mod.isEnabled() ? ((0xBB << 24) | (accentCol & 0xFFFFFF)) : (cardHover ? 0x66FFFFFF : RenderUtil.BORDER_SUBTLE);
            RenderUtil.drawFeatherBox(ctx, cx, cy, cardW, cardH,
                    cardHover ? RenderUtil.BG_CARD_HOVER : RenderUtil.BG_CARD, border);
            // Crisp 2px colored left stripe on every module card
            ctx.fill(cx, cy + 2, cx + 2, cy + cardH - 2, mod.isEnabled() ? accentCol : ((0x55 << 24) | (accentCol & 0xFFFFFF)));

            // Title & Talen+ badge
            String titleTxt = mod.getName() + (mod.isRequiresPlus() ? " +" : "");
            ctx.drawText(textRenderer, titleTxt, cx + 8, cy + 8, mod.isRequiresPlus() ? 0xFFF59E0B : (mod.isEnabled() ? accentCol : RenderUtil.TEXT_PRIMARY), true);

            // Toggle Switch or TALEN+ Lock
            boolean lockedPlus = mod.isRequiresPlus() && !TalenClient.getInstance().getCosmeticManager().hasTalenPlus();
            if (lockedPlus) {
                RenderUtil.drawFeatherBox(ctx, cx + cardW - 44, cy + 7, 36, 12, 0x33F59E0B, 0xAAF59E0B);
                ctx.drawText(textRenderer, "TALEN+", cx + cardW - 41, cy + 9, 0xFFF59E0B, false);
            } else {
                RenderUtil.drawToggleSwitch(ctx, cx + cardW - 34, cy + 7, 26, 12, mod.isEnabled());
            }

            // Description (truncated neatly)
            String desc = textRenderer.trimToWidth(mod.getDescription(), cardW - 16);
            ctx.drawText(textRenderer, desc, cx + 8, cy + 23, RenderUtil.TEXT_SECONDARY, false);

            // Options button (bottom left)
            if (!mod.getSettings().isEmpty() || mod instanceof HudModule) {
                int optX = cx + 8;
                int optY = cy + cardH - 18;
                int optW = 54;
                int optH = 13;
                boolean optHover = isInside(mouseX, mouseY, optX, optY, optW, optH);
                RenderUtil.drawFeatherBox(ctx, optX, optY, optW, optH,
                        optHover ? 0x44FFFFFF : 0x22FFFFFF, 0x33FFFFFF);
                ctx.drawText(textRenderer, "Options", optX + 8, optY + 3, RenderUtil.TEXT_PRIMARY, false);
            }
        }
    }

    private void renderModuleSettings(DrawContext ctx, int areaX, int areaY, int areaW, int areaH, int mouseX, int mouseY) {
        int totalH = 36 + editingModule.getSettings().size() * 30 + (editingModule instanceof HudModule ? 34 : 0);
        double maxScroll = Math.max(0, totalH - areaH);
        settingsScrollOffset = Math.max(0, Math.min(settingsScrollOffset, maxScroll));

        int y = areaY + 4 - (int) settingsScrollOffset;

        // Enabled toggle row
        RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 26, RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
        ctx.drawText(textRenderer, "Enabled", areaX + 10, y + 9, RenderUtil.TEXT_PRIMARY, false);
        RenderUtil.drawToggleSwitch(ctx, areaX + areaW - 36, y + 7, 26, 12, editingModule.isEnabled());
        y += 32;

        // Module Settings
        for (Setting<?> setting : editingModule.getSettings()) {
            RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 26, RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
            ctx.drawText(textRenderer, setting.getName(), areaX + 10, y + 9, RenderUtil.TEXT_PRIMARY, false);

            if (setting instanceof Setting.BooleanSetting boolSet) {
                RenderUtil.drawToggleSwitch(ctx, areaX + areaW - 36, y + 7, 26, 12, boolSet.getValue());
            } else if (setting instanceof Setting.NumberSetting numSet) {
                int sw = 110;
                int sx = areaX + areaW - sw - 46;
                int sy = y + 11;
                double pct = (numSet.getValue() - numSet.getMin()) / (numSet.getMax() - numSet.getMin());
                int fillW = (int) (sw * pct);

                ctx.fill(sx, sy, sx + sw, sy + 4, 0xFF2D3342);
                ctx.fill(sx, sy, sx + fillW, sy + 4, RenderUtil.ACCENT);
                RenderUtil.drawFeatherBox(ctx, sx + fillW - 3, sy - 3, 6, 10, 0xFFFFFFFF, 0);

                String valStr = numSet.getStep() < 0.1
                        ? String.format(Locale.US, "%.2f", numSet.getValue())
                        : String.format(Locale.US, "%.1f", numSet.getValue());
                ctx.drawText(textRenderer, valStr, sx + sw + 10, y + 9, RenderUtil.TEXT_SECONDARY, false);
            }
            y += 30;
        }

        // Color Presets for HUD Modules
        if (editingModule instanceof HudModule hud) {
            RenderUtil.drawFeatherBox(ctx, areaX, y, areaW, 28, RenderUtil.BG_CARD, RenderUtil.BORDER_SUBTLE);
            ctx.drawText(textRenderer, "Text Color", areaX + 10, y + 10, RenderUtil.TEXT_PRIMARY, false);

            int swX = areaX + areaW - (COLOR_PRESETS.length * 20) - 8;
            int swY = y + 6;
            for (int col : COLOR_PRESETS) {
                boolean selected = (hud.getTextColor() == col);
                RenderUtil.drawFeatherBox(ctx, swX, swY, 16, 16, 0xFF000000 | col,
                        selected ? 0xFFFFFFFF : 0x55000000);
                swX += 20;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int hx = winX + SIDEBAR_W + 10;
        int hy = winY + 10;

        // TR / EN Language toggle button
        int langX = winX + winW - 64;
        if (isInside(mouseX, mouseY, langX, hy, 28, 20)) {
            LangManager.toggle();
            TalenClient.getInstance().saveConfig();
            return true;
        }

        // Close button
        int closeX = winX + winW - 30;
        if (isInside(mouseX, mouseY, closeX, hy, 20, 20)) {
            close();
            return true;
        }

        // Sidebar: Categories
        int catY = winY + 46;
        for (Category cat : Category.values()) {
            if (isInside(mouseX, mouseY, winX + 8, catY, SIDEBAR_W - 16, 22)) {
                this.selectedCategory = cat;
                this.editingModule = null;
                this.scrollOffset = 0;
                this.searchFocused = false;
                this.profileInputFocused = false;
                this.friendInputFocused = false;
                this.configNotice = "";
                if (cat == Category.STORE) {
                    TalenClient.getInstance().getCosmeticManager().refreshWalletAndOwnedAsync(true);
                } else if (cat == Category.FRIENDS) {
                    TalenClient.getInstance().getCosmeticManager().refreshFriendsAsync(true);
                }
                return true;
            }
            catY += 26;
        }

        // Sidebar: Edit HUD button
        int hudBtnX = winX + 10;
        int hudBtnW = SIDEBAR_W - 20;
        int hudBtnY = winY + winH - 34;
        if (isInside(mouseX, mouseY, hudBtnX, hudBtnY, hudBtnW, 24)) {
            TalenClient.getInstance().saveConfig();
            if (this.client != null) {
                this.client.setScreen(new HudEditorScreen(this));
            }
            return true;
        }

        // Header: Back or Search
        if (editingModule != null) {
            if (isInside(mouseX, mouseY, hx, hy, 60, 20)) {
                editingModule = null;
                return true;
            }
        } else {
            searchFocused = isInside(mouseX, mouseY, hx, hy, 190, 20);
            if (searchFocused) return true;
        }

        // Content area clicks
        int contentX = winX + SIDEBAR_W + 10;
        int contentY = winY + HEADER_H + 6;
        int contentW = winW - SIDEBAR_W - 20;
        int contentH = winH - HEADER_H - 14;

        if (!isInside(mouseX, mouseY, contentX, contentY, contentW, contentH)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (editingModule != null) {
            return handleSettingsClick(mouseX, mouseY, contentX, contentY, contentW);
        } else if (selectedCategory == Category.STORE) {
            return handleStoreClick(mouseX, mouseY, contentX, contentY, contentW);
        } else if (selectedCategory == Category.FRIENDS) {
            return handleFriendsClick(mouseX, mouseY, contentX, contentY, contentW);
        } else if (selectedCategory == Category.CONFIGS) {
            return handleConfigsClick(mouseX, mouseY, contentX, contentY, contentW);
        } else {
            return handleGridClick(mouseX, mouseY, contentX, contentY, contentW);
        }
    }

    private boolean handleStoreClick(double mouseX, double mouseY, int areaX, int areaY, int areaW) {
        CosmeticManager cm = TalenClient.getInstance().getCosmeticManager();
        List<CosmeticManager.CosmeticItem> items = cm.getCatalog();
        String msg = cm.getLastStoreMessage();
        int y = areaY + 4 - (int) scrollOffset + ((msg != null && !msg.isEmpty()) ? 16 : 0);
        int btnW = 58;

        for (CosmeticManager.CosmeticItem item : items) {
            boolean isAura = item.id.startsWith("aura_");
            boolean isHat = item.id.startsWith("hat_");
            boolean isPet = item.id.startsWith("pet_");
            boolean isWing = item.id.startsWith("wing_");
            boolean isSpecial = isAura || isHat || isPet || isWing;

            if (cm.isOwned(item.id)) {
                if (isSpecial) {
                    int eqW = 80;
                    int eqX = areaX + areaW - eqW - 8;
                    if (isInside(mouseX, mouseY, eqX, y + 8, eqW, 18)) {
                        if (isAura) cm.setEquippedAura(item.id.equals(cm.getEquippedAura()) ? "none" : item.id);
                        else if (isHat) cm.setEquippedHat(item.id.equals(cm.getEquippedHat()) ? "none" : item.id);
                        else if (isPet) cm.setEquippedPet(item.id.equals(cm.getEquippedPet()) ? "none" : item.id);
                        else if (isWing) cm.setEquippedWings(item.id.equals(cm.getEquippedWings()) ? "none" : item.id);
                        TalenClient.getInstance().saveConfig();
                        return true;
                    }
                } else {
                    int capeX = areaX + areaW - (btnW * 2) - 14;
                    int elytraX = areaX + areaW - btnW - 8;

                    if (isInside(mouseX, mouseY, capeX, y + 8, btnW, 18)) {
                        cm.setEquippedCape(item.id);
                        TalenClient.getInstance().saveConfig();
                        return true;
                    }
                    if (isInside(mouseX, mouseY, elytraX, y + 8, btnW, 18)) {
                        cm.setEquippedElytra(item.id);
                        TalenClient.getInstance().saveConfig();
                        return true;
                    }
                }
            } else {
                int buyW = 92;
                int buyX = areaX + areaW - buyW - 8;
                if (isInside(mouseX, mouseY, buyX, y + 8, buyW, 18)) {
                    cm.buyWithWalletAsync(item.id, item.name);
                    return true;
                }
            }
            y += 40;
        }
        return false;
    }

    private boolean handleFriendsClick(double mouseX, double mouseY, int areaX, int areaY, int areaW) {
        CosmeticManager cm = TalenClient.getInstance().getCosmeticManager();
        int y = areaY + 4;
        int addBtnW = 68;
        int inputW = areaW - addBtnW - 8;

        friendInputFocused = isInside(mouseX, mouseY, areaX, y, inputW, 22);
        if (friendInputFocused) return true;

        int addX = areaX + inputW + 8;
        if (isInside(mouseX, mouseY, addX, y, addBtnW, 22)) {
            String fName = newFriendName.trim();
            if (!fName.isEmpty()) {
                cm.addFriendAsync(fName);
                newFriendName = "";
                friendInputFocused = false;
            }
            return true;
        }

        y += 30;
        for (CosmeticManager.FriendEntry f : cm.getFriendsList()) {
            int delX = areaX + areaW - 42;
            if (isInside(mouseX, mouseY, delX, y + 6, 34, 18)) {
                cm.removeFriendAsync(f.username);
                return true;
            }
            y += 35;
        }
        return false;
    }

    private boolean handleConfigsClick(double mouseX, double mouseY, int areaX, int areaY, int areaW) {
        int y = areaY + 4;
        int saveBtnW = 68;
        int inputW = areaW - saveBtnW - 8;

        profileInputFocused = isInside(mouseX, mouseY, areaX, y, inputW, 22);
        if (profileInputFocused) return true;

        int saveX = areaX + inputW + 8;
        if (isInside(mouseX, mouseY, saveX, y, saveBtnW, 22)) {
            String name = newProfileName.trim();
            if (!name.isEmpty()) {
                if (TalenClient.getInstance().getConfigManager().saveProfile(name, TalenClient.getInstance().getModuleManager())) {
                    configNotice = "Kaydedildi: " + name;
                    newProfileName = "";
                    profileInputFocused = false;
                }
            }
            return true;
        }

        y += 28;
        if (!configNotice.isEmpty()) y += 14;

        List<String> profiles = TalenClient.getInstance().getConfigManager().listProfiles();
        for (String prof : profiles) {
            boolean isBuiltIn = prof.equalsIgnoreCase("HazeBox_Elytra_PvP") || prof.equalsIgnoreCase("BruhhBox_Elytra_PvP") || prof.equalsIgnoreCase("Default");
            int loadW = 48;
            int loadX = areaX + areaW - (isBuiltIn ? loadW + 8 : loadW + 46);

            if (isInside(mouseX, mouseY, loadX, y + 6, loadW, 18)) {
                if (TalenClient.getInstance().getConfigManager().loadProfile(prof, TalenClient.getInstance().getModuleManager())) {
                    configNotice = "Yuklendi: " + prof.replace('_', ' ');
                }
                return true;
            }

            if (!isBuiltIn) {
                int delX = areaX + areaW - 40;
                if (isInside(mouseX, mouseY, delX, y + 6, 32, 18)) {
                    TalenClient.getInstance().getConfigManager().deleteProfile(prof);
                    configNotice = "Silindi: " + prof.replace('_', ' ');
                    return true;
                }
            }

            y += 35;
        }
        return false;
    }

    private boolean handleGridClick(double mouseX, double mouseY, int areaX, int areaY, int areaW) {
        List<Module> list = getFilteredModules();
        int cols = 2;
        int gap = 8;
        int cardW = (areaW - gap) / cols;
        int cardH = 56;

        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = areaX + col * (cardW + gap);
            int cy = areaY + row * (cardH + gap) - (int) scrollOffset;

            if (isInside(mouseX, mouseY, cx, cy, cardW, cardH)) {
                boolean lockedPlus = mod.isRequiresPlus() && !TalenClient.getInstance().getCosmeticManager().hasTalenPlus();
                if (lockedPlus) {
                    this.selectedCategory = Category.STORE;
                    TalenClient.getInstance().getCosmeticManager().setLastStoreMessage(mod.getName() + " icin Talen+ (Pro) gerekir — siteden alabilirsin!");
                    return true;
                }
                if ((!mod.getSettings().isEmpty() || mod instanceof HudModule)
                        && isInside(mouseX, mouseY, cx + 8, cy + cardH - 18, 54, 13)) {
                    this.editingModule = mod;
                    this.settingsScrollOffset = 0;
                    this.searchFocused = false;
                } else {
                    mod.toggle();
                    TalenClient.getInstance().saveConfig();
                }
                return true;
            }
        }
        return false;
    }

    private boolean handleSettingsClick(double mouseX, double mouseY, int areaX, int areaY, int areaW) {
        int y = areaY + 4 - (int) settingsScrollOffset;

        // Enabled toggle row
        if (isInside(mouseX, mouseY, areaX, y, areaW, 26)) {
            editingModule.toggle();
            TalenClient.getInstance().saveConfig();
            return true;
        }
        y += 32;

        for (Setting<?> setting : editingModule.getSettings()) {
            if (isInside(mouseX, mouseY, areaX, y, areaW, 26)) {
                if (setting instanceof Setting.BooleanSetting boolSet) {
                    boolSet.toggle();
                    TalenClient.getInstance().saveConfig();
                    return true;
                } else if (setting instanceof Setting.NumberSetting numSet) {
                    int sw = 110;
                    int sx = areaX + areaW - sw - 46;
                    if (mouseX >= sx - 6 && mouseX <= sx + sw + 6) {
                        this.draggingSlider = numSet;
                        this.sliderX = sx;
                        this.sliderW = sw;
                        updateSlider(mouseX);
                        return true;
                    }
                }
            }
            y += 30;
        }

        if (editingModule instanceof HudModule hud) {
            int swX = areaX + areaW - (COLOR_PRESETS.length * 20) - 8;
            int swY = y + 6;
            for (int col : COLOR_PRESETS) {
                if (isInside(mouseX, mouseY, swX, swY, 16, 16)) {
                    hud.setTextColor(col);
                    hud.chroma.setValue(false);
                    TalenClient.getInstance().saveConfig();
                    return true;
                }
                swX += 20;
            }
        }

        return false;
    }

    private void updateSlider(double mouseX) {
        if (draggingSlider == null) return;
        double pct = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderW));
        double val = draggingSlider.getMin() + pct * (draggingSlider.getMax() - draggingSlider.getMin());
        draggingSlider.setValue(val);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != null) {
            updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null) {
            draggingSlider = null;
            TalenClient.getInstance().saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (editingModule == null) {
            scrollOffset -= amount * 18;
        } else {
            settingsScrollOffset -= amount * 18;
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (friendInputFocused && selectedCategory == Category.FRIENDS && editingModule == null) {
            if (chr >= 32 && newFriendName.length() < 16) {
                newFriendName += chr;
                return true;
            }
        }
        if (profileInputFocused && selectedCategory == Category.CONFIGS && editingModule == null) {
            if (chr >= 32 && newProfileName.length() < 22) {
                newProfileName += chr;
                return true;
            }
        }
        if (searchFocused && editingModule == null) {
            if (chr >= 32 && searchQuery.length() < 24) {
                searchQuery += chr;
                scrollOffset = 0;
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (editingModule != null) {
                editingModule = null;
                return true;
            }
            close();
            return true;
        }
        if (friendInputFocused && selectedCategory == Category.FRIENDS && editingModule == null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !newFriendName.isEmpty()) {
                newFriendName = newFriendName.substring(0, newFriendName.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER) {
                String fName = newFriendName.trim();
                if (!fName.isEmpty()) {
                    TalenClient.getInstance().getCosmeticManager().addFriendAsync(fName);
                    newFriendName = "";
                }
                friendInputFocused = false;
                return true;
            }
        }
        if (profileInputFocused && selectedCategory == Category.CONFIGS && editingModule == null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !newProfileName.isEmpty()) {
                newProfileName = newProfileName.substring(0, newProfileName.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER) {
                String name = newProfileName.trim();
                if (!name.isEmpty()) {
                    TalenClient.getInstance().getConfigManager().saveProfile(name, TalenClient.getInstance().getModuleManager());
                    configNotice = "Kaydedildi: " + name;
                    newProfileName = "";
                }
                profileInputFocused = false;
                return true;
            }
        }
        if (searchFocused && editingModule == null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scrollOffset = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER) {
                searchFocused = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
