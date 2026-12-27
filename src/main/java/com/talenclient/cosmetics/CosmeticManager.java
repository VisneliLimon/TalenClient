package com.talenclient.cosmetics;

import com.talenclient.TalenClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CosmeticManager {
    public static String API_BASE_URL = "http://localhost:3000";

    public static class CosmeticItem {
        public final String id;
        public final String name;
        public final String tag;
        public final String priceLabel;
        public final int primaryRgb;
        public final int accentRgb;
        public final int trimRgb;

        public CosmeticItem(String id, String name, String tag, String priceLabel, int primaryRgb, int accentRgb, int trimRgb) {
            this.id = id;
            this.name = name;
            this.tag = tag;
            this.priceLabel = priceLabel;
            this.primaryRgb = primaryRgb;
            this.accentRgb = accentRgb;
            this.trimRgb = trimRgb;
        }
    }

    public static class PlayerCosmeticState {
        public final String cape;
        public final String elytra;
        public final String aura;
        public final String hat;
        public final String pet;
        public final String wings;

        public PlayerCosmeticState(String cape, String elytra, String aura, String hat, String pet, String wings) {
            this.cape = cape != null ? cape : "none";
            this.elytra = elytra != null ? elytra : "none";
            this.aura = aura != null ? aura : "none";
            this.hat = hat != null ? hat : "none";
            this.pet = pet != null ? pet : "none";
            this.wings = wings != null ? wings : "none";
        }
    }

    public static class FriendEntry {
        public final String username;
        public final boolean online;
        public final String serverIp;

        public FriendEntry(String username, boolean online, String serverIp) {
            this.username = username;
            this.online = online;
            this.serverIp = serverIp != null ? serverIp : "Cevrimdisi";
        }
    }

    private volatile List<FriendEntry> friendsList = new ArrayList<>();
    private long lastFriendsRefreshMs = 0L;
    private long lastHeartbeatMs = 0L;

    private final List<CosmeticItem> catalog = new ArrayList<>();
    private final Map<String, Identifier> textureCache = new HashMap<>();
    private final Map<UUID, PlayerCosmeticState> remotePlayers = new ConcurrentHashMap<>();
    private final Set<UUID> pendingFetches = ConcurrentHashMap.newKeySet();
    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "TalenClient-Cosmetics");
        t.setDaemon(true);
        return t;
    });

    private String equippedCape = "talen_ember";
    private String equippedElytra = "talen_ember";
    private String equippedAura = "none";
    private String equippedHat = "none";
    private String equippedPet = "none";
    private String equippedWings = "none";
    private String equippedSkin = "cengo";
    private int particleTick = 0;
    private volatile int walletBalanceTry = 0;
    private volatile boolean talenPlus = false;
    private volatile String lastStoreMessage = "";
    private final Set<String> ownedCosmetics = ConcurrentHashMap.newKeySet();
    private long lastWalletRefreshMs = 0L;

    public CosmeticManager() {
        catalog.add(new CosmeticItem("none", "Varsayilan (Kapali)", "Standart", "Ucretsiz", 0x1E212A, 0x4B5563, 0x374151));
        catalog.add(new CosmeticItem("talen_ember", "Talen Ember", "Imza Alev", "Ucretsiz", 0x0E0F12, 0xE05A2B, 0xF2F2F2));
        catalog.add(new CosmeticItem("obsidian_carbon", "Obsidian Hex", "Karbon Ag", "99 TL", 0x121419, 0xE05A2B, 0x2F3542));
        catalog.add(new CosmeticItem("frost_slate", "Frost Crystal", "Buz Kristali", "129 TL", 0x0B1624, 0x38BDF8, 0xE0F2FE));
        catalog.add(new CosmeticItem("crimson_gold", "Royal Crown", "Kraliyet Taci", "149 TL", 0x1F0A10, 0xF59E0B, 0xFEF08A));
        catalog.add(new CosmeticItem("phantom_void", "Void Eye", "End Gozu", "149 TL", 0x090612, 0xA855F7, 0xF5D0FE));
        catalog.add(new CosmeticItem("solar_flare", "Solar Eclipse", "Gunes Tutulmasi", "199 TL", 0x170D05, 0xF97316, 0xFEF08A));
        catalog.add(new CosmeticItem("dragon_scale", "Dragon Scale", "Ejderha Pulu", "179 TL", 0x071712, 0x10B981, 0x6EE7B7));
        catalog.add(new CosmeticItem("sakura_blade", "Sakura Katana", "Samuray", "179 TL", 0x140E21, 0xF472B6, 0xE5E7EB));
        catalog.add(new CosmeticItem("cyber_glitch", "Cyber Glitch", "Neon Matrix", "199 TL", 0x07090F, 0x06B6D4, 0xEC4899));
        catalog.add(new CosmeticItem("inferno_wings", "Inferno Phoenix", "Anka Kanadi", "249 TL", 0x1A0806, 0xEF4444, 0xFACC15));
        catalog.add(new CosmeticItem("galaxy_nebula", "Galaxy Nebula", "Galaksi", "219 TL", 0x10082A, 0x8B5CF6, 0xF472B6));
        catalog.add(new CosmeticItem("blood_moon", "Blood Moon", "Kanli Ay", "199 TL", 0x20060A, 0xDC2626, 0xFCA5A5));
        catalog.add(new CosmeticItem("emerald_phantom", "Phantom Skull", "Hayalet", "219 TL", 0x061A1C, 0x10B981, 0x38BDF8));
        catalog.add(new CosmeticItem("golden_lightning", "Thunder Bolt", "Yildirim", "199 TL", 0x0C122A, 0xFACC15, 0x38BDF8));
        catalog.add(new CosmeticItem("rose_angel", "Rose Angel", "Gul Melek", "219 TL", 0x2A101E, 0xFB7185, 0xFFF1F2));
        catalog.add(new CosmeticItem("prism_chroma", "Prism Crystal", "Prizma RGB", "249 TL", 0x120E22, 0x38BDF8, 0xF472B6));
        // Auras (Yuruyus & Zemin Efektleri — 10 Tek Renk + 6 Kombo/Chroma!)
        catalog.add(new CosmeticItem("aura_chroma", "RGB Chroma Aura", "Yuruyus • RGB", "219 TL", 0x120E22, 0x38BDF8, 0xF472B6));
        catalog.add(new CosmeticItem("aura_sunset", "Sunset (Turuncu-Pembe) Aura", "Yuruyus • Kombo", "169 TL", 0x1E0D14, 0xF97316, 0xF472B6));
        catalog.add(new CosmeticItem("aura_cyber", "Cyber (Mavi-Mor) Aura", "Yuruyus • Kombo", "169 TL", 0x0A1024, 0x06B6D4, 0xA855F7));
        catalog.add(new CosmeticItem("aura_galaxy", "Galaxy (Mor-Pembe) Aura", "Yuruyus • Kombo", "169 TL", 0x120826, 0x8B5CF6, 0xF472B6));
        catalog.add(new CosmeticItem("aura_toxic", "Toxic (Yesil-Sari) Aura", "Yuruyus • Kombo", "169 TL", 0x0A1C10, 0x10B981, 0xFACC15));
        catalog.add(new CosmeticItem("aura_blood_gold", "Blood Gold (Kirmizi-Altin)", "Yuruyus • Kombo", "179 TL", 0x22080A, 0xEF4444, 0xFACC15));
        catalog.add(new CosmeticItem("aura_ember", "Ember Turuncu Aura", "Yuruyus", "129 TL", 0x1A0B06, 0xF97316, 0xFACC15));
        catalog.add(new CosmeticItem("aura_frost", "Frost Mavi Aura", "Yuruyus", "129 TL", 0x091624, 0x38BDF8, 0xE0F2FE));
        catalog.add(new CosmeticItem("aura_void", "Void Mor Aura", "Yuruyus", "149 TL", 0x0B0617, 0xA855F7, 0xF5D0FE));
        catalog.add(new CosmeticItem("aura_sakura", "Sakura Pembe Aura", "Yuruyus", "149 TL", 0x1A0E1E, 0xF472B6, 0xFCE7F3));
        catalog.add(new CosmeticItem("aura_shadow_ash", "Shadow Gri Aura", "Yuruyus", "139 TL", 0x141519, 0x9CA3AF, 0xE5E7EB));
        catalog.add(new CosmeticItem("aura_red", "Crimson Kirmizi Aura", "Yuruyus", "139 TL", 0x1F090A, 0xEF4444, 0xFCA5A5));
        catalog.add(new CosmeticItem("aura_green", "Emerald Yesil Aura", "Yuruyus", "139 TL", 0x071A12, 0x10B981, 0x6EE7B7));
        catalog.add(new CosmeticItem("aura_gold", "Gold Sari Aura", "Yuruyus", "149 TL", 0x1C1606, 0xFACC15, 0xFEF08A));
        catalog.add(new CosmeticItem("aura_white", "Pearl Beyaz Aura", "Yuruyus", "139 TL", 0x18191D, 0xF8FAFC, 0xFFFFFF));
        catalog.add(new CosmeticItem("aura_black", "Obsidian Siyah Aura", "Yuruyus", "149 TL", 0x09090B, 0x27272A, 0x71717A));
        // Headwear / Halos (3D Hale — 6 Kombo/Chroma + 10 Tek Renk!)
        catalog.add(new CosmeticItem("hat_chroma_halo", "RGB Chroma Halo", "3D Halo • RGB", "199 TL", 0x120E22, 0x38BDF8, 0xF472B6));
        catalog.add(new CosmeticItem("hat_sunset_halo", "Sunset (Turuncu-Pembe) Halo", "3D Halo • Kombo", "159 TL", 0x1E0D14, 0xF97316, 0xF472B6));
        catalog.add(new CosmeticItem("hat_cyber_halo", "Cyber (Mavi-Mor) Halo", "3D Halo • Kombo", "159 TL", 0x0A1024, 0x06B6D4, 0xA855F7));
        catalog.add(new CosmeticItem("hat_galaxy_halo", "Galaxy (Mor-Pembe) Halo", "3D Halo • Kombo", "159 TL", 0x120826, 0x8B5CF6, 0xF472B6));
        catalog.add(new CosmeticItem("hat_toxic_halo", "Toxic (Yesil-Sari) Halo", "3D Halo • Kombo", "159 TL", 0x0A1C10, 0x10B981, 0xFACC15));
        catalog.add(new CosmeticItem("hat_blood_halo", "Blood Gold (Kirmizi-Altin)", "3D Halo • Kombo", "169 TL", 0x22080A, 0xEF4444, 0xFACC15));
        catalog.add(new CosmeticItem("hat_ember_halo", "Ember Turuncu Halo", "Halo", "119 TL", 0x170E05, 0xF97316, 0xFEF08A));
        catalog.add(new CosmeticItem("hat_frost_crown", "Frost Mavi Halo", "Halo", "119 TL", 0x0A1826, 0x38BDF8, 0xFFFFFF));
        catalog.add(new CosmeticItem("hat_void_ring", "Void Mor Halo", "Halo", "139 TL", 0x0F071C, 0xA855F7, 0xF5D0FE));
        catalog.add(new CosmeticItem("hat_sakura_halo", "Sakura Pembe Halo", "Halo", "129 TL", 0x1A0E1E, 0xF472B6, 0xFCE7F3));
        catalog.add(new CosmeticItem("hat_gray_halo", "Shadow Gri Halo", "Halo", "119 TL", 0x141519, 0x9CA3AF, 0xE5E7EB));
        catalog.add(new CosmeticItem("hat_red_halo", "Crimson Kirmizi Halo", "Halo", "129 TL", 0x1F090A, 0xEF4444, 0xFCA5A5));
        catalog.add(new CosmeticItem("hat_green_halo", "Emerald Yesil Halo", "Halo", "129 TL", 0x071A12, 0x10B981, 0x6EE7B7));
        catalog.add(new CosmeticItem("hat_gold_halo", "Gold Sari Halo", "Halo", "139 TL", 0x1C1606, 0xFACC15, 0xFEF08A));
        catalog.add(new CosmeticItem("hat_white_halo", "Pearl Beyaz Halo", "Halo", "119 TL", 0x18191D, 0xF8FAFC, 0xFFFFFF));
        catalog.add(new CosmeticItem("hat_black_halo", "Obsidian Siyah Halo", "Halo", "139 TL", 0x09090B, 0x27272A, 0x71717A));
        // 3D Pets — Ucan Petler (Havada) & Yuruyen Petler (Yerde)!
        catalog.add(new CosmeticItem("pet_fly_dragon", "Mini Ender Dragon (Ucan)", "3D Ucan Pet", "249 TL", 0x16121C, 0xA855F7, 0xF5D0FE));
        catalog.add(new CosmeticItem("pet_fly_phoenix", "Mini Anka Kusu (Ucan)", "3D Ucan Pet", "239 TL", 0x240C06, 0xF97316, 0xFEF08A));
        catalog.add(new CosmeticItem("pet_fly_drone", "Cyber Holo Drone (Ucan)", "3D Ucan Pet", "219 TL", 0x0C1322, 0x06B6D4, 0xEC4899));
        catalog.add(new CosmeticItem("pet_ground_wolf", "Shadow Kurt (Yerde)", "3D Yer Peti", "219 TL", 0x2A2D36, 0x6B7280, 0xE5E7EB));
        catalog.add(new CosmeticItem("pet_ground_fox", "Ember Tilki (Yerde)", "3D Yer Peti", "219 TL", 0x3D1A08, 0xF97316, 0xFFF7ED));
        catalog.add(new CosmeticItem("pet_ground_cat", "Sakura Kedi (Yerde)", "3D Yer Peti", "219 TL", 0x38192C, 0xF472B6, 0xFCE7F3));
        catalog.add(new CosmeticItem("pet_ground_panda", "Royal Panda (Yerde)", "3D Yer Peti", "229 TL", 0x16161A, 0xF5F5F7, 0xE5E7EB));
        catalog.add(new CosmeticItem("pet_ground_slime", "Neon Slime (Yerde Ziplayan)", "3D Yer Peti", "199 TL", 0x064E3B, 0x10B981, 0x6EE7B7));
        catalog.add(new CosmeticItem("pet_ember_wisp", "Ember Turuncu Pet", "Pet", "169 TL", 0x1A0A05, 0xF97316, 0xFEF08A));
        catalog.add(new CosmeticItem("pet_frost_sprite", "Frost Mavi Pet", "Pet", "169 TL", 0x081524, 0x38BDF8, 0xE0F2FE));
        catalog.add(new CosmeticItem("pet_void_drone", "Void Mor Pet", "Pet", "189 TL", 0x0A0514, 0xA855F7, 0xE9D5FF));
        catalog.add(new CosmeticItem("pet_sakura_wisp", "Sakura Pembe Pet", "Pet", "179 TL", 0x1A0E1E, 0xF472B6, 0xFCE7F3));
        catalog.add(new CosmeticItem("pet_gray_wisp", "Shadow Gri Pet", "Pet", "169 TL", 0x141519, 0x9CA3AF, 0xE5E7EB));
        catalog.add(new CosmeticItem("pet_red_wisp", "Crimson Kirmizi Pet", "Pet", "169 TL", 0x1F090A, 0xEF4444, 0xFCA5A5));
        catalog.add(new CosmeticItem("pet_green_wisp", "Emerald Yesil Pet", "Pet", "169 TL", 0x071A12, 0x10B981, 0x6EE7B7));
        catalog.add(new CosmeticItem("pet_gold_wisp", "Gold Sari Pet", "Pet", "179 TL", 0x1C1606, 0xFACC15, 0xFEF08A));
        catalog.add(new CosmeticItem("pet_white_wisp", "Pearl Beyaz Pet", "Pet", "169 TL", 0x18191D, 0xF8FAFC, 0xFFFFFF));
        catalog.add(new CosmeticItem("pet_black_wisp", "Obsidian Siyah Pet", "Pet", "179 TL", 0x09090B, 0x27272A, 0x71717A));
        // 3D Animated Wings (3D Kanatlar — 5 Ozel Tasarim)
        catalog.add(new CosmeticItem("wing_ember_phoenix", "Ember Anka Kanadi", "3D Kanat", "229 TL", 0x1A0805, 0xF97316, 0xFEF08A));
        catalog.add(new CosmeticItem("wing_frost_angel", "Frost Melek Kanadi", "3D Kanat", "229 TL", 0x081726, 0x38BDF8, 0xFFFFFF));
        catalog.add(new CosmeticItem("wing_void_dragon", "Void Ejder Kanadi", "3D Kanat", "249 TL", 0x0D051A, 0xA855F7, 0xF5D0FE));
        catalog.add(new CosmeticItem("wing_sakura_butterfly", "Sakura Kelebek Kanadi", "3D Kanat", "229 TL", 0x1A0E1E, 0xF472B6, 0xFCE7F3));
        catalog.add(new CosmeticItem("wing_gold_seraph", "Gold Seraph Kanadi", "3D Kanat", "249 TL", 0x1F1505, 0xFACC15, 0xFFFFFF));
        catalog.add(new CosmeticItem("wing_chroma_prism", "RGB Chroma Kanat", "3D Kanat • RGB", "299 TL", 0x120E22, 0x38BDF8, 0xF472B6));
        ownedCosmetics.add("none");
        ownedCosmetics.add("talen_ember");
    }

    public String getEquippedAura() { return equippedAura; }
    public void setEquippedAura(String id) { this.equippedAura = id != null ? id : "none"; syncSelfToApiAsync(); }
    public String getEquippedHat() { return equippedHat; }
    public void setEquippedHat(String id) { this.equippedHat = id != null ? id : "none"; syncSelfToApiAsync(); }
    public String getEquippedPet() { return equippedPet; }
    public void setEquippedPet(String id) { this.equippedPet = id != null ? id : "none"; syncSelfToApiAsync(); }
    public String getEquippedWings() { return equippedWings; }
    public void setEquippedWings(String id) { this.equippedWings = id != null ? id : "none"; syncSelfToApiAsync(); }
    public String getEquippedSkin() { return equippedSkin; }
    public void setEquippedSkin(String id) { this.equippedSkin = id != null ? id : "none"; }

    public CosmeticItem findItem(String id) {
        if (id == null) return null;
        for (CosmeticItem c : catalog) {
            if (c.id.equals(id)) return c;
        }
        return null;
    }

    public String getRemoteAura(UUID uuid) {
        PlayerCosmeticState st = getOrFetchRemoteState(uuid);
        return st != null ? st.aura : "none";
    }

    public String getRemoteHat(UUID uuid) {
        PlayerCosmeticState st = getOrFetchRemoteState(uuid);
        return st != null ? st.hat : "none";
    }

    public String getRemotePet(UUID uuid) {
        PlayerCosmeticState st = getOrFetchRemoteState(uuid);
        return st != null ? st.pet : "none";
    }

    public String getRemoteWings(UUID uuid) {
        PlayerCosmeticState st = getOrFetchRemoteState(uuid);
        return st != null ? st.wings : "none";
    }

    public List<FriendEntry> getFriendsList() {
        return friendsList;
    }

    public void refreshFriendsAsync(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && (now - lastFriendsRefreshMs) < 10000L) return;
        lastFriendsRefreshMs = now;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) return;
        String username = mc.getSession().getUsername();
        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/friends/list/" + java.net.URLEncoder.encode(username, StandardCharsets.UTF_8));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                if (conn.getResponseCode() == 200) {
                    try (InputStreamReader r = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
                        if (obj.has("friends") && obj.get("friends").isJsonArray()) {
                            List<FriendEntry> next = new ArrayList<>();
                            obj.getAsJsonArray("friends").forEach(el -> {
                                JsonObject fo = el.getAsJsonObject();
                                next.add(new FriendEntry(
                                        fo.get("username").getAsString(),
                                        fo.has("online") && fo.get("online").getAsBoolean(),
                                        fo.has("serverIp") ? fo.get("serverIp").getAsString() : "Cevrimdisi"
                                ));
                            });
                            friendsList = next;
                        }
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    public void addFriendAsync(String friendName) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null || friendName == null || friendName.trim().isEmpty()) return;
        String username = mc.getSession().getUsername();
        String target = friendName.trim();
        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/friends/add");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                conn.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"username\":\"" + username + "\",\"friend\":\"" + target + "\"}";
                conn.getOutputStream().write(payload.getBytes(StandardCharsets.UTF_8));
                conn.getResponseCode();
                refreshFriendsAsync(true);
            } catch (Exception ignored) {}
        });
    }

    public void removeFriendAsync(String friendName) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null || friendName == null) return;
        String username = mc.getSession().getUsername();
        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/friends/remove");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                conn.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"username\":\"" + username + "\",\"friend\":\"" + friendName + "\"}";
                conn.getOutputStream().write(payload.getBytes(StandardCharsets.UTF_8));
                conn.getResponseCode();
                refreshFriendsAsync(true);
            } catch (Exception ignored) {}
        });
    }

    private void sendPresenceHeartbeatIfDue(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        if ((now - lastHeartbeatMs) < 20000L || mc.getSession() == null) return;
        lastHeartbeatMs = now;
        String username = mc.getSession().getUsername();
        String srv = (mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address != null)
                ? mc.getCurrentServerEntry().address
                : (mc.isInSingleplayer() ? "Tek Oyunculu" : "Ana Menu");
        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/friends/heartbeat");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(1200);
                conn.setReadTimeout(1200);
                conn.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"username\":\"" + username + "\",\"serverIp\":\"" + srv.replace("\"", "") + "\"}";
                conn.getOutputStream().write(payload.getBytes(StandardCharsets.UTF_8));
                conn.getResponseCode();
            } catch (Exception ignored) {}
        });
    }

    public Identifier getSkinTexture() {
        if ("cengo".equalsIgnoreCase(equippedSkin)) {
            return new Identifier(TalenClient.MOD_ID, "textures/skins/cengo.png");
        }
        return null;
    }

    private org.joml.Vector3f getAccentVector(String id, int fallbackRgb) {
        int rgb = fallbackRgb;
        for (CosmeticItem c : catalog) {
            if (c.id.equals(id)) { rgb = c.accentRgb; break; }
        }
        return new org.joml.Vector3f(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f);
    }

    public void tickCosmeticEffects() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.world == null || mc.isPaused()) return;
        sendPresenceHeartbeatIfDue(mc);
        particleTick++;
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        boolean firstPerson = mc.options.getPerspective().isFirstPerson();
        boolean moving = mc.player.getVelocity().horizontalLengthSquared() > 0.002;

        // Subtle realistic footstep trail & dual-color/chroma elemental sparks complementing the 3D Ground Aura
        if (!"none".equals(equippedAura) && moving && (particleTick % 2 == 0)) {
            org.joml.Vector3f colVec;
            if ("aura_chroma".equals(equippedAura)) {
                float hue = (System.currentTimeMillis() % 3500L) / 3500.0f;
                int rgb = java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f);
                colVec = new org.joml.Vector3f(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f);
            } else {
                CosmeticItem ci = findItem(equippedAura);
                int rgb = (ci != null) ? ((particleTick % 4 == 0) ? ci.trimRgb : ci.accentRgb) : 0xF97316;
                colVec = new org.joml.Vector3f(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f);
            }
            var dust = new net.minecraft.particle.DustParticleEffect(colVec, 0.78f);
            double spreadX = (Math.random() - 0.5) * 0.36;
            double spreadZ = (Math.random() - 0.5) * 0.36;
            mc.world.addImportantParticle(dust, true, px + spreadX, py + 0.07, pz + spreadZ, 0, 0.015, 0);
            if ("aura_shadow_ash".equals(equippedAura) || "aura_black".equals(equippedAura)) {
                mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.SMOKE, true, px + spreadX * 0.5, py + 0.06, pz + spreadZ * 0.5, 0, 0.018, 0);
            } else if ("aura_sakura".equals(equippedAura) || "aura_sunset".equals(equippedAura)) {
                mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.CHERRY_LEAVES, true, px + spreadX, py + 0.14, pz + spreadZ, 0, 0.01, 0);
            } else if ("aura_frost".equals(equippedAura) || "aura_cyber".equals(equippedAura)) {
                mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.SNOWFLAKE, true, px + spreadX, py + 0.14, pz + spreadZ, 0, 0.01, 0);
            } else if ("aura_ember".equals(equippedAura) || "aura_blood_gold".equals(equippedAura)) {
                mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.SMALL_FLAME, true, px + spreadX, py + 0.10, pz + spreadZ, 0, 0.015, 0);
            } else if ("aura_galaxy".equals(equippedAura) || "aura_chroma".equals(equippedAura)) {
                mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.END_ROD, true, px + spreadX, py + 0.10, pz + spreadZ, 0, 0.012, 0);
            }
        }

        // Occasional delicate sakura petals drifting off the 3D Sakura Halo
        if ("hat_sakura_halo".equals(equippedHat) && !firstPerson && (particleTick % 7 == 0)) {
            double pa = particleTick * 0.25;
            mc.world.addImportantParticle(net.minecraft.particle.ParticleTypes.CHERRY_LEAVES, true,
                    px + Math.cos(pa) * 0.34, py + mc.player.getHeight() + 0.50, pz + Math.sin(pa) * 0.34, 0, -0.012, 0);
        }
    }

    public int getWalletBalanceTry() {
        return walletBalanceTry;
    }

    public boolean hasTalenPlus() {
        return talenPlus;
    }

    public String getLastStoreMessage() {
        return lastStoreMessage;
    }

    public void setLastStoreMessage(String msg) {
        this.lastStoreMessage = msg != null ? msg : "";
    }

    public boolean isOwned(String id) {
        return talenPlus || "none".equals(id) || "talen_ember".equals(id) || ownedCosmetics.contains(id);
    }

    public void refreshWalletAndOwnedAsync(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && (now - lastWalletRefreshMs) < 8000L) return;
        lastWalletRefreshMs = now;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) return;
        String username = mc.getSession().getUsername();
        String uuid = mc.getSession().getUuid() != null ? mc.getSession().getUuid().replace("-", "").toLowerCase() : "";

        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/wallet/" + java.net.URLEncoder.encode(username, StandardCharsets.UTF_8));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                if (conn.getResponseCode() == 200) {
                    try (InputStreamReader r = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
                        if (obj.has("balanceTry")) walletBalanceTry = obj.get("balanceTry").getAsInt();
                        if (obj.has("isPlus")) talenPlus = obj.get("isPlus").getAsBoolean();
                    }
                }
            } catch (Exception ignored) {}

            if (!uuid.isEmpty()) {
                try {
                    URL url = new URL(API_BASE_URL + "/api/cosmetics/" + uuid);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(1500);
                    conn.setReadTimeout(1500);
                    if (conn.getResponseCode() == 200) {
                        try (InputStreamReader r = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                            JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
                            if (obj.has("owned") && obj.get("owned").isJsonArray()) {
                                obj.getAsJsonArray("owned").forEach(el -> ownedCosmetics.add(el.getAsString()));
                            }
                            if (obj.has("isPlus") && obj.get("isPlus").getAsBoolean()) {
                                talenPlus = true;
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        });
    }

    public void buyWithWalletAsync(String itemId, String itemName) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) return;
        String username = mc.getSession().getUsername();
        String uuid = mc.getSession().getUuid() != null ? mc.getSession().getUuid().replace("-", "").toLowerCase() : "";
        lastStoreMessage = "Satin aliniyor...";

        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/wallet/buy");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(2500);
                conn.setReadTimeout(2500);
                conn.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"username\":\"" + username + "\",\"uuid\":\"" + uuid + "\",\"itemId\":\"" + itemId + "\"}";
                conn.getOutputStream().write(payload.getBytes(StandardCharsets.UTF_8));

                int code = conn.getResponseCode();
                var stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                if (stream != null) {
                    try (InputStreamReader r = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                        JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
                        if (code == 200 && obj.has("ok") && obj.get("ok").getAsBoolean()) {
                            ownedCosmetics.add(itemId);
                            if (obj.has("balanceTry")) walletBalanceTry = obj.get("balanceTry").getAsInt();
                            this.equippedCape = itemId;
                            this.equippedElytra = itemId;
                            TalenClient.getInstance().saveConfig();
                            lastStoreMessage = itemName + " satin alindi ve kusanildi! Kalan: " + walletBalanceTry + " TL";
                        } else {
                            lastStoreMessage = obj.has("error") ? obj.get("error").getAsString() : "Satin alma basarisiz.";
                        }
                    }
                }
            } catch (Exception e) {
                lastStoreMessage = "Magaza sunucusuna baglanilamadi.";
            }
        });
    }

    public List<CosmeticItem> getCatalog() {
        return Collections.unmodifiableList(catalog);
    }

    public String getEquippedCape() {
        return equippedCape;
    }

    public void setEquippedCape(String id) {
        this.equippedCape = id != null ? id : "none";
        syncSelfToApiAsync();
    }

    public String getEquippedElytra() {
        return equippedElytra;
    }

    public void setEquippedElytra(String id) {
        this.equippedElytra = id != null ? id : "none";
        syncSelfToApiAsync();
    }

    public Identifier getCapeTexture() {
        if ("none".equals(equippedCape)) return null;
        return getOrCreateTexture(equippedCape);
    }

    public Identifier getElytraTexture() {
        if ("none".equals(equippedElytra)) return null;
        return getOrCreateTexture(equippedElytra);
    }

    public Identifier getCapeTextureForPlayer(UUID uuid) {
        if (uuid == null) return null;
        PlayerCosmeticState state = getOrFetchRemoteState(uuid);
        if (state == null || "none".equals(state.cape)) return null;
        return getOrCreateTexture(state.cape);
    }

    public Identifier getElytraTextureForPlayer(UUID uuid) {
        if (uuid == null) return null;
        PlayerCosmeticState state = getOrFetchRemoteState(uuid);
        if (state == null || "none".equals(state.elytra)) return null;
        return getOrCreateTexture(state.elytra);
    }

    private PlayerCosmeticState getOrFetchRemoteState(UUID uuid) {
        PlayerCosmeticState cached = remotePlayers.get(uuid);
        if (cached != null) return cached;
        if (pendingFetches.add(uuid)) {
            networkExecutor.submit(() -> {
                try {
                    String compactUuid = uuid.toString().replace("-", "");
                    URL url = new URL(API_BASE_URL + "/api/cosmetics/" + compactUuid);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(1500);
                    conn.setReadTimeout(1500);
                    conn.setRequestProperty("User-Agent", "TalenClient/" + TalenClient.VERSION);
                    if (conn.getResponseCode() == 200) {
                        try (InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                            JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
                            String cape = obj.has("equippedCape") ? obj.get("equippedCape").getAsString() : "none";
                            String elytra = obj.has("equippedElytra") ? obj.get("equippedElytra").getAsString() : "none";
                            String aura = obj.has("equippedAura") ? obj.get("equippedAura").getAsString() : "none";
                            String hat = obj.has("equippedHat") ? obj.get("equippedHat").getAsString() : "none";
                            String pet = obj.has("equippedPet") ? obj.get("equippedPet").getAsString() : "none";
                            String wings = obj.has("equippedWings") ? obj.get("equippedWings").getAsString() : "none";
                            remotePlayers.put(uuid, new PlayerCosmeticState(cape, elytra, aura, hat, pet, wings));
                            return;
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    pendingFetches.remove(uuid);
                }
                remotePlayers.put(uuid, new PlayerCosmeticState("none", "none", "none", "none", "none", "none"));
            });
        }
        return null;
    }

    private void syncSelfToApiAsync() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null || mc.getSession().getUuid() == null) return;
        String uuid = mc.getSession().getUuid().replace("-", "");
        String cape = this.equippedCape;
        String elytra = this.equippedElytra;
        String aura = this.equippedAura;
        String hat = this.equippedHat;
        String pet = this.equippedPet;
        String wings = this.equippedWings;
        networkExecutor.submit(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/cosmetics/equip");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                conn.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"uuid\":\"" + uuid + "\",\"cape\":\"" + cape + "\",\"elytra\":\"" + elytra
                        + "\",\"aura\":\"" + aura + "\",\"hat\":\"" + hat + "\",\"pet\":\"" + pet + "\",\"wings\":\"" + wings + "\"}";
                conn.getOutputStream().write(payload.getBytes(StandardCharsets.UTF_8));
                conn.getResponseCode();
            } catch (Exception ignored) {}
        });
    }

    private Identifier getOrCreateTexture(String id) {
        if (textureCache.containsKey(id)) return textureCache.get(id);
        CosmeticItem item = null;
        for (CosmeticItem c : catalog) {
            if (c.id.equals(id)) { item = c; break; }
        }
        if (item == null || "none".equals(item.id)) return null;

        // Use our crisp pre-rendered 8x HD (512x256) Cape & Elytra PNG assets directly!
        Identifier ident = new Identifier(TalenClient.MOD_ID, "textures/capes/" + item.id + ".png");
        textureCache.put(id, ident);
        return ident;
    }

    // 4x HD Cape & Elytra Texture Generator (256x128)
    // Cape Front Face: x in [4..43], y in [4..67] (40x64 HD pixels)
    // Cape Back Face:  x in [48..87], y in [4..67] (40x64 HD pixels)
    // Elytra Wings:    x in [88..183], y in [0..87] (96x88 HD pixels)
    private static final int TEX_W = 256;
    private static final int TEX_H = 128;

    private NativeImage generateUniqueCapeAndElytra(CosmeticItem item) {
        NativeImage img = new NativeImage(TEX_W, TEX_H, true);
        int baseTop = item.primaryRgb;
        int baseMid = darken(item.primaryRgb, 0.72f);
        int baseBot = darken(item.primaryRgb, 0.38f);
        int accent = item.accentRgb;
        int trim = item.trimRgb;

        // 1. Fill full texture with smooth vertical gradient
        for (int y = 0; y < TEX_H; y++) {
            float t = (float) y / (TEX_H - 1);
            int rowRgb = blendRgb(baseTop, baseBot, t);
            int abgr = rgbToAbgr(rowRgb);
            for (int x = 0; x < TEX_W; x++) {
                img.setColor(x, y, abgr);
            }
        }

        // 2. Draped fabric shading & sleek double border on Cape Front [4..43, 4..67] and Back [48..87, 4..67]
        renderCapeFabricBase(img, 4, 4, 40, 64, baseTop, baseMid, baseBot, accent, trim);
        renderCapeFabricBase(img, 48, 4, 40, 64, darken(baseTop, 0.85f), darken(baseMid, 0.85f), darken(baseBot, 0.85f), darken(accent, 0.75f), darken(trim, 0.75f));

        // 3. Base Elytra wing gradient & edge trim
        for (int y = 4; y < 86; y++) {
            float ty = (y - 4) / 82.0f;
            int wingCol = blendRgb(baseTop, blendRgb(baseBot, accent, 0.28f), ty);
            for (int x = 92; x < 180; x++) {
                float edgeDist = Math.min(x - 92, 179 - x) / 44.0f;
                int shaded = blendRgb(darken(wingCol, 0.65f), wingCol, Math.min(1f, edgeDist * 1.8f));
                putRgb(img, x, y, shaded);
            }
        }

        // 4. High-Resolution Unique Artwork per Cape
        switch (item.id) {
            case "obsidian_carbon" -> drawHexCarbonHD(img, baseTop, accent, trim);
            case "frost_slate" -> drawFrostCrystalHD(img, baseTop, accent, trim);
            case "crimson_gold" -> drawRoyalCrownHD(img, baseTop, accent, trim);
            case "phantom_void" -> drawVoidEyeHD(img, baseTop, accent, trim);
            case "solar_flare" -> drawSolarEclipseHD(img, baseTop, accent, trim);
            case "dragon_scale" -> drawDragonScaleHD(img, baseTop, accent, trim);
            case "sakura_blade" -> drawSakuraKatanaHD(img, baseTop, accent, trim);
            case "cyber_glitch" -> drawCyberGlitchHD(img, baseTop, accent, trim);
            case "inferno_wings" -> drawInfernoPhoenixHD(img, baseTop, accent, trim);
            default -> drawTalenEmberHD(img, baseTop, accent, trim);
        }

        return img;
    }

    private void renderCapeFabricBase(NativeImage img, int ox, int oy, int w, int h, int topRgb, int midRgb, int botRgb, int accentRgb, int trimRgb) {
        for (int ly = 0; ly < h; ly++) {
            float ty = (float) ly / (h - 1);
            int vCol = ty < 0.5f ? blendRgb(topRgb, midRgb, ty * 2f) : blendRgb(midRgb, botRgb, (ty - 0.5f) * 2f);
            // Subtle bottom accent glow
            if (ty > 0.72f) {
                float g = (ty - 0.72f) / 0.28f;
                vCol = blendRgb(vCol, accentRgb, g * 0.26f);
            }
            for (int lx = 0; lx < w; lx++) {
                // Cloth fold + vignette shading from edges
                float nx = Math.abs((lx - (w - 1) / 2.0f) / ((w - 1) / 2.0f));
                float fold = (float) (Math.sin(lx * 0.42) * 0.04);
                int col = darken(vCol, Math.max(0.55f, Math.min(1.08f, 1.0f - nx * nx * 0.28f + fold)));
                putRgb(img, ox + lx, oy + ly, col);
            }
        }
        // Sleek outer metallic trim + inner dark bevel + corner diamonds
        int borderCol = blendRgb(accentRgb, trimRgb, 0.25f);
        int innerCol = darken(accentRgb, 0.45f);
        for (int lx = 0; lx < w; lx++) {
            putRgb(img, ox + lx, oy, borderCol);
            putRgb(img, ox + lx, oy + h - 1, borderCol);
            if (lx > 1 && lx < w - 2) {
                putRgb(img, ox + lx, oy + 2, innerCol);
                putRgb(img, ox + lx, oy + h - 3, innerCol);
            }
        }
        for (int ly = 0; ly < h; ly++) {
            putRgb(img, ox, oy + ly, borderCol);
            putRgb(img, ox + w - 1, oy + ly, borderCol);
            if (ly > 1 && ly < h - 2) {
                putRgb(img, ox + 2, oy + ly, innerCol);
                putRgb(img, ox + w - 3, oy + ly, innerCol);
            }
        }
        // Corner highlights
        int[][] corners = {{1, 1}, {w - 2, 1}, {1, h - 2}, {w - 2, h - 2}};
        for (int[] c : corners) {
            putRgb(img, ox + c[0], oy + c[1], trimRgb);
        }
    }

    private void putRgb(NativeImage img, int x, int y, int rgb) {
        if (x >= 0 && x < TEX_W && y >= 0 && y < TEX_H) img.setColor(x, y, rgbToAbgr(rgb));
    }

    private void blendPixel(NativeImage img, int x, int y, int rgb, float alpha) {
        if (x < 0 || x >= TEX_W || y < 0 || y >= TEX_H || alpha <= 0f) return;
        if (alpha >= 1f) { putRgb(img, x, y, rgb); return; }
        int abgr = img.getColor(x, y);
        int br = abgr & 0xFF;
        int bg = (abgr >> 8) & 0xFF;
        int bb = (abgr >> 16) & 0xFF;
        int origRgb = (br << 16) | (bg << 8) | bb;
        putRgb(img, x, y, blendRgb(origRgb, rgb, alpha));
    }

    private void drawGlow(NativeImage img, double cx, double cy, double radius, int rgb, float maxAlpha, int minX, int maxX, int minY, int maxY) {
        int x0 = Math.max(minX, (int) Math.floor(cx - radius));
        int x1 = Math.min(maxX, (int) Math.ceil(cx + radius));
        int y0 = Math.max(minY, (int) Math.floor(cy - radius));
        int y1 = Math.min(maxY, (int) Math.ceil(cy + radius));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double d = Math.hypot(x - cx, y - cy);
                if (d < radius) {
                    float f = (float) (1.0 - d / radius);
                    blendPixel(img, x, y, rgb, f * f * maxAlpha);
                }
            }
        }
    }

    private void drawLineHD(NativeImage img, double x1, double y1, double x2, double y2, double thickness, int rgb) {
        int steps = (int) Math.ceil(Math.hypot(x2 - x1, y2 - y1) * 2.5);
        if (steps < 1) steps = 1;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double px = x1 + (x2 - x1) * t;
            double py = y1 + (y2 - y1) * t;
            int r = (int) Math.ceil(thickness);
            for (int dy = -r; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    double dist = Math.hypot(dx, dy);
                    if (dist <= thickness) {
                        float a = dist <= thickness - 0.7 ? 1.0f : (float) Math.max(0.0, (thickness - dist) / 0.7);
                        blendPixel(img, (int) Math.round(px) + dx, (int) Math.round(py) + dy, rgb, a);
                    }
                }
            }
        }
    }

    private void fillCircleHD(NativeImage img, double cx, double cy, double r, int rgb) {
        int ri = (int) Math.ceil(r + 1);
        for (int dy = -ri; dy <= ri; dy++) {
            for (int dx = -ri; dx <= ri; dx++) {
                double d = Math.hypot(dx, dy);
                if (d <= r) {
                    float a = d <= r - 0.8 ? 1.0f : (float) Math.max(0.0, (r - d) / 0.8);
                    blendPixel(img, (int) Math.round(cx) + dx, (int) Math.round(cy) + dy, rgb, a);
                }
            }
        }
    }

    private void drawTalenEmberHD(NativeImage img, int base, int accent, int trim) {
        // Warm ember aura behind the Talen "T" emblem
        drawGlow(img, 23.5, 34.0, 17.0, accent, 0.45f, 5, 42, 5, 66);
        // Bottom ember flame gradient bars
        for (int y = 52; y <= 65; y++) {
            float f = (y - 52) / 13.0f;
            for (int x = 6; x <= 41; x++) {
                double wave = Math.sin(x * 0.45) * 2.2;
                if (y > 56 + wave) {
                    blendPixel(img, x, y, blendRgb(accent, 0xFACC15, f * 0.65f), f * 0.55f);
                }
            }
        }
        // Crisp geometric Talen "T" Monogram (centered at x=23.5, y=33)
        // Top crossbar with angled beveled ends
        for (int y = 20; y <= 24; y++) {
            int pad = (y - 20) / 2;
            for (int x = 12 + pad; x <= 35 - pad; x++) {
                putRgb(img, x, y, y == 20 ? 0xFFFFFF : trim);
            }
        }
        // Vertical stem tapering cleanly to a spear point
        for (int y = 25; y <= 48; y++) {
            int halfW = y > 43 ? Math.max(0, (48 - y) / 2) : 2;
            for (int x = 23 - halfW; x <= 24 + halfW; x++) {
                putRgb(img, x, y, trim);
            }
        }
        // Signature Ember Orange diagonal slash cutting across the "T"
        drawLineHD(img, 13, 44, 34, 24, 1.8, accent);
        drawLineHD(img, 14, 43, 33, 25, 0.7, 0xFACC15);

        // Fiery Elytra wings with sharp glowing tips
        for (int y = 8; y < 84; y++) {
            for (int x = 94; x < 178; x++) {
                if (y > 64) {
                    float f = (y - 64) / 20.0f;
                    blendPixel(img, x, y, blendRgb(accent, 0xFACC15, f * 0.5f), f * 0.85f);
                }
                if (x == 94 || x == 95 || x == 176 || x == 177 || y == 82 || y == 83) {
                    putRgb(img, x, y, accent);
                }
            }
        }
    }

    private void drawHexCarbonHD(NativeImage img, int base, int accent, int trim) {
        // True geometric honeycomb weave across the 40x64 cape canvas
        int hexLine = blendRgb(base, 0x4B5563, 0.55f);
        for (int y = 6; y <= 65; y++) {
            for (int x = 6; x <= 41; x++) {
                int gx = (x - 6) % 8;
                int gy = (y - 6) % 6;
                boolean shift = (((y - 6) / 6) % 2) == 1;
                int sx = shift ? (gx + 4) % 8 : gx;
                if (gy == 0 && sx >= 2 && sx <= 6) putRgb(img, x, y, hexLine);
                else if ((gy == 1 || gy == 2) && (sx == 1 || sx == 7)) putRgb(img, x, y, hexLine);
                else if ((gy == 4 || gy == 5) && (sx == 1 || sx == 7)) putRgb(img, x, y, hexLine);
            }
        }
        // Glowing Ember Circuit traces & central diamond core
        drawGlow(img, 23.5, 34.0, 14.0, accent, 0.42f, 6, 41, 6, 65);
        drawLineHD(img, 23.5, 14, 23.5, 24, 1.0, accent);
        drawLineHD(img, 23.5, 44, 23.5, 56, 1.0, accent);
        drawLineHD(img, 12, 24, 18, 30, 0.9, accent);
        drawLineHD(img, 35, 24, 29, 30, 0.9, accent);
        drawLineHD(img, 12, 44, 18, 38, 0.9, accent);
        drawLineHD(img, 35, 44, 29, 38, 0.9, accent);
        // Diamond core
        drawLineHD(img, 23.5, 24, 31, 34, 1.4, accent);
        drawLineHD(img, 31, 34, 23.5, 44, 1.4, accent);
        drawLineHD(img, 23.5, 44, 16, 34, 1.4, accent);
        drawLineHD(img, 16, 34, 23.5, 24, 1.4, accent);
        fillCircleHD(img, 23.5, 34, 3.0, 0xFACC15);

        // Carbon weave + glowing ribs on Elytra
        for (int y = 8; y < 84; y++) {
            for (int x = 94; x < 178; x++) {
                if ((x + y) % 8 == 0 || (x - y + 200) % 8 == 0) blendPixel(img, x, y, hexLine, 0.55f);
                if (x == 96 || x == 136 || x == 175 || y == 82) putRgb(img, x, y, accent);
            }
        }
    }

    private void drawFrostCrystalHD(NativeImage img, int base, int accent, int trim) {
        double cx = 23.5, cy = 34.0;
        drawGlow(img, cx, cy, 18.0, accent, 0.48f, 6, 41, 6, 65);
        // Crisp 6-pointed snowflake with crystalline branches
        for (int i = 0; i < 6; i++) {
            double ang = Math.toRadians(i * 60.0 - 90.0);
            double ex = cx + Math.cos(ang) * 14.0;
            double ey = cy + Math.sin(ang) * 14.0;
            drawLineHD(img, cx, cy, ex, ey, 1.2, trim);
            drawLineHD(img, cx, cy, cx + Math.cos(ang) * 12.0, cy + Math.sin(ang) * 12.0, 0.6, 0xFFFFFF);
            // Side frost barbs at 65% length
            double bx = cx + Math.cos(ang) * 8.5;
            double by = cy + Math.sin(ang) * 8.5;
            drawLineHD(img, bx, by, bx + Math.cos(ang + 0.75) * 4.5, by + Math.sin(ang + 0.75) * 4.5, 0.9, accent);
            drawLineHD(img, bx, by, bx + Math.cos(ang - 0.75) * 4.5, by + Math.sin(ang - 0.75) * 4.5, 0.9, accent);
        }
        fillCircleHD(img, cx, cy, 3.0, 0xFFFFFF);
        // Shimmering snow flecks
        int[][] specks = {{10, 14}, {36, 16}, {11, 52}, {35, 55}, {23, 58}};
        for (int[] s : specks) fillCircleHD(img, s[0], s[1], 1.1, 0xE0F2FE);
        // Frosted crystalline Elytra
        for (int y = 8; y < 84; y++) {
            for (int x = 94; x < 178; x++) {
                if (y > 62) blendPixel(img, x, y, trim, ((y - 62) / 22.0f) * 0.7f);
                if (y == 10 || y == 82) putRgb(img, x, y, accent);
            }
        }
    }

    private void drawRoyalCrownHD(NativeImage img, int base, int accent, int trim) {
        // Deep velvet vertical imperial sash
        for (int y = 6; y <= 65; y++) {
            for (int x = 18; x <= 29; x++) {
                blendPixel(img, x, y, 0x450A0A, 0.55f);
            }
            putRgb(img, 18, y, darken(accent, 0.7f));
            putRgb(img, 29, y, darken(accent, 0.7f));
        }
        drawGlow(img, 23.5, 33.0, 16.0, accent, 0.38f, 6, 41, 6, 65);
        // Detailed HD 5-point Royal Crown (x: 11..36, y: 24..40)
        for (int y = 35; y <= 40; y++) {
            for (int x = 12; x <= 35; x++) {
                putRgb(img, x, y, (y == 35 || y == 40) ? trim : accent);
            }
        }
        // Crown spires
        drawLineHD(img, 12, 35, 11, 25, 1.5, accent);
        drawLineHD(img, 11, 25, 17, 32, 1.4, accent);
        drawLineHD(img, 17, 32, 23.5, 22, 1.6, trim);
        drawLineHD(img, 23.5, 22, 30, 32, 1.6, trim);
        drawLineHD(img, 30, 32, 36, 25, 1.4, accent);
        drawLineHD(img, 36, 25, 35, 35, 1.5, accent);
        // Fill interior of crown body
        for (int y = 31; y <= 35; y++) {
            for (int x = 13; x <= 34; x++) putRgb(img, x, y, accent);
        }
        // Crown tip orbs & ruby centerpiece jewel
        fillCircleHD(img, 11, 24, 1.6, trim);
        fillCircleHD(img, 23.5, 21, 2.0, 0xFFFFFF);
        fillCircleHD(img, 36, 24, 1.6, trim);
        fillCircleHD(img, 23.5, 37.5, 2.0, 0xDC2626);
        fillCircleHD(img, 16.5, 37.5, 1.3, 0x38BDF8);
        fillCircleHD(img, 30.5, 37.5, 1.3, 0x38BDF8);
        // Royal golden Elytra bars
        for (int y = 8; y < 84; y++) {
            for (int x = 94; x < 178; x++) {
                if (x <= 96 || x >= 175 || y <= 10 || y >= 81) putRgb(img, x, y, accent);
                else if (y == 26 || y == 48 || y == 68) putRgb(img, x, y, trim);
            }
        }
    }

    private void drawVoidEyeHD(NativeImage img, int base, int accent, int trim) {
        double cx = 23.5, cy = 34.0;
        drawGlow(img, cx, cy, 19.0, accent, 0.55f, 6, 41, 6, 65);
        // Almond-shaped glowing Void Eye
        for (int y = 24; y <= 44; y++) {
            for (int x = 8; x <= 39; x++) {
                double nx = (x - cx) / 14.5;
                double ny = (y - cy) / 7.5;
                double almond = nx * nx + ny * ny / Math.max(0.05, (1.0 - Math.abs(nx) * 0.65));
                if (almond <= 1.0) {
                    int col = blendRgb(accent, trim, (float) Math.max(0, 1.0 - almond));
                    putRgb(img, x, y, col);
                }
            }
        }
        // Glowing iris ring & razor-sharp vertical black slit pupil
        fillCircleHD(img, cx, cy, 5.2, 0xE879F9);
        fillCircleHD(img, cx, cy, 3.8, 0xFFFFFF);
        for (int y = 29; y <= 39; y++) {
            int hw = Math.abs(y - 34) <= 2 ? 1 : 0;
            for (int x = 23 - hw; x <= 24 + hw; x++) putRgb(img, x, y, 0x05020A);
        }
        // Orbiting cosmic starlight sparks
        int[][] stars = {{10, 15}, {36, 17}, {13, 53}, {34, 51}, {24, 12}, {23, 58}};
        for (int[] s : stars) fillCircleHD(img, s[0], s[1], 1.2, trim);
        // Cosmic rift veins on Elytra
        for (int i = 0; i < 4; i++) {
            drawLineHD(img, 96 + i * 20, 10, 114 + i * 18, 82, 1.5, accent);
            drawLineHD(img, 98 + i * 20, 10, 116 + i * 18, 82, 0.6, trim);
        }
    }

    private void drawSolarEclipseHD(NativeImage img, int base, int accent, int trim) {
        double cx = 23.5, cy = 34.0;
        // Outer golden coronal glow + radial flare rays
        drawGlow(img, cx, cy, 20.0, accent, 0.60f, 6, 41, 6, 65);
        for (int i = 0; i < 12; i++) {
            double ang = Math.toRadians(i * 30.0);
            double len = (i % 2 == 0) ? 16.5 : 13.0;
            drawLineHD(img, cx + Math.cos(ang) * 7.5, cy + Math.sin(ang) * 7.5,
                    cx + Math.cos(ang) * len, cy + Math.sin(ang) * len, 1.1, (i % 2 == 0) ? trim : accent);
        }
        // Bright solar corona ring
        fillCircleHD(img, cx, cy, 9.6, trim);
        fillCircleHD(img, cx, cy, 8.6, 0xFFFFFF);
        // Pitch-black eclipsed moon disc
        fillCircleHD(img, cx, cy, 7.2, 0x070402);
        // Sunburst Elytra rays
        for (int i = 0; i < 6; i++) {
            drawLineHD(img, 136, 10, 94 + i * 16, 82, 1.8, (i % 2 == 0) ? accent : trim);
        }
    }

    private void drawDragonScaleHD(NativeImage img, int base, int accent, int trim) {
        // Overlapping curved emerald dragon scales with 3D specular highlight
        for (int y = 6; y <= 65; y++) {
            for (int x = 6; x <= 41; x++) {
                int row = (y - 6) / 6;
                int lx = (x - 6 + (row % 2 == 0 ? 0 : 4)) % 8;
                int ly = (y - 6) % 6;
                double dist = Math.hypot(lx - 3.5, ly - 1.2);
                if (dist >= 3.2 && dist <= 4.3) {
                    putRgb(img, x, y, accent);
                } else if (dist < 1.8) {
                    blendPixel(img, x, y, trim, 0.35f);
                } else if (dist > 4.3) {
                    blendPixel(img, x, y, 0x020A07, 0.5f);
                }
            }
        }
        // Glowing jade dorsal spine down the center
        for (int y = 12; y <= 58; y += 8) {
            drawGlow(img, 23.5, y, 4.5, accent, 0.55f, 6, 41, 6, 65);
            fillCircleHD(img, 23.5, y, 1.8, trim);
        }
        // Dragon wing ribs on Elytra
        drawLineHD(img, 96, 10, 176, 10, 2.0, accent);
        drawLineHD(img, 96, 10, 96, 82, 2.0, accent);
        drawLineHD(img, 136, 10, 136, 82, 2.0, accent);
        drawLineHD(img, 176, 10, 176, 82, 2.0, accent);
        drawLineHD(img, 96, 42, 176, 42, 1.4, trim);
    }

    private void drawSakuraKatanaHD(NativeImage img, int base, int accent, int trim) {
        drawGlow(img, 23.5, 34.0, 17.0, accent, 0.32f, 6, 41, 6, 65);
        // Razor-sharp diagonal silver-white Katana blade
        drawLineHD(img, 35, 14, 15, 46, 1.9, trim);
        drawLineHD(img, 35, 14, 15, 46, 0.8, 0xFFFFFF);
        // Golden Tsuba (sword guard)
        drawLineHD(img, 11, 43, 19, 49, 1.7, 0xF59E0B);
        // Wrapped dark hilt
        drawLineHD(img, 14, 48, 9, 56, 1.8, 0x1E1B2E);
        drawLineHD(img, 14, 48, 9, 56, 0.6, accent);
        // Multi-pixel cherry blossom petals floating across the cloak
        int[][] petals = {{12, 18}, {18, 22}, {33, 28}, {36, 38}, {28, 46}, {32, 54}, {22, 56}, {10, 32}};
        for (int[] p : petals) {
            fillCircleHD(img, p[0], p[1], 1.8, accent);
            putRgb(img, p[0], p[1], 0xFCE7F3);
        }
        // Blossom-dusted Elytra wings
        for (int y = 12; y < 80; y += 9) {
            for (int x = 100; x < 174; x += 13) {
                if ((x + y) % 3 == 0) fillCircleHD(img, x, y, 2.0, accent);
            }
        }
    }

    private void drawCyberGlitchHD(NativeImage img, int base, int accent, int trim) {
        // Subtle horizontal CRT scanlines
        for (int y = 6; y <= 65; y += 2) {
            for (int x = 6; x <= 41; x++) blendPixel(img, x, y, 0x000000, 0.25f);
        }
        drawGlow(img, 23.5, 34.0, 16.0, accent, 0.35f, 6, 41, 6, 65);
        // Chromatic-aberration double cyber chevron
        drawLineHD(img, 12, 26, 23.5, 37, 2.0, trim);
        drawLineHD(img, 23.5, 37, 35, 26, 2.0, trim);
        drawLineHD(img, 11, 25, 23.5, 36, 1.6, accent);
        drawLineHD(img, 23.5, 36, 34, 25, 1.6, accent);
        // Lower neon chevron
        drawLineHD(img, 15, 37, 23.5, 45, 1.4, accent);
        drawLineHD(img, 23.5, 45, 32, 37, 1.4, accent);
        // Layered glitch bars
        int[][] bars = {{8, 15, 18, 1}, {24, 19, 38, 0}, {10, 50, 26, 1}, {20, 55, 39, 0}};
        for (int[] b : bars) {
            int col = b[3] == 1 ? accent : trim;
            for (int x = b[0]; x <= b[2]; x++) { putRgb(img, x, b[1], col); putRgb(img, x, b[1] + 1, col); }
        }
        // Matrix digital rain on Elytra
        for (int x = 98; x < 174; x += 8) {
            for (int y = 10; y < 82; y += 12) {
                drawLineHD(img, x, y, x, y + 6, 1.0, (x % 16 == 0) ? trim : accent);
            }
        }
    }

    private void drawInfernoPhoenixHD(NativeImage img, int base, int accent, int trim) {
        int ember = 0xF97316;
        // Molten rising fire base
        for (int y = 44; y <= 65; y++) {
            float f = (y - 44) / 21.0f;
            int fireCol = blendRgb(accent, trim, f * 0.85f);
            for (int x = 6; x <= 41; x++) {
                double flameWave = Math.sin(x * 0.55) * 3.5;
                if (y > 49 + flameWave) blendPixel(img, x, y, fireCol, f * 0.78f);
            }
        }
        drawGlow(img, 23.5, 33.0, 18.0, ember, 0.50f, 6, 41, 6, 65);
        // Swept HD Phoenix Wings
        drawLineHD(img, 23.5, 35, 10, 20, 2.4, accent);
        drawLineHD(img, 23.5, 35, 37, 20, 2.4, accent);
        drawLineHD(img, 23.5, 35, 12, 27, 2.0, ember);
        drawLineHD(img, 23.5, 35, 35, 27, 2.0, ember);
        drawLineHD(img, 23.5, 36, 15, 34, 1.6, trim);
        drawLineHD(img, 23.5, 36, 32, 34, 1.6, trim);
        // Phoenix crest, torso & tail plume
        drawLineHD(img, 23.5, 22, 23.5, 47, 2.0, trim);
        fillCircleHD(img, 23.5, 22, 2.4, 0xFFFFFF);
        // Blazing gradient Elytra
        for (int y = 8; y < 84; y++) {
            float f = (y - 8) / 76.0f;
            int col = f < 0.5f ? blendRgb(accent, ember, f * 2f) : blendRgb(ember, trim, (f - 0.5f) * 2f);
            for (int x = 94; x < 178; x++) {
                if ((x + y) % 3 == 0 || y > 62) blendPixel(img, x, y, col, 0.72f);
            }
        }
    }

    private int blendRgb(int c1, int c2, float t) {
        if (t <= 0f) return c1;
        if (t >= 1f) return c2;
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }

    private int darken(int rgb, float factor) {
        int r = Math.min(255, Math.max(0, (int) (((rgb >> 16) & 0xFF) * factor)));
        int g = Math.min(255, Math.max(0, (int) (((rgb >> 8) & 0xFF) * factor)));
        int b = Math.min(255, Math.max(0, (int) ((rgb & 0xFF) * factor)));
        return (r << 16) | (g << 8) | b;
    }

    private int rgbToAbgr(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return (0xFF << 24) | (b << 16) | (g << 8) | r;
    }
}
