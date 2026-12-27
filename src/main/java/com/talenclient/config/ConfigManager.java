package com.talenclient.config;

import com.talenclient.TalenClient;
import com.talenclient.module.HudModule;
import com.talenclient.module.Module;
import com.talenclient.module.ModuleManager;
import com.talenclient.module.Setting;
import com.talenclient.util.LangManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;
    private final Path profilesDir;
    private String activeProfile = "Default";

    public ConfigManager() {
        Path cfgDir = FabricLoader.getInstance().getConfigDir();
        this.configPath = cfgDir.resolve("talenclient.json");
        this.profilesDir = cfgDir.resolve("talenclient").resolve("profiles");
        ensureBuiltInProfiles();
    }

    public String getActiveProfile() {
        return activeProfile;
    }

    public void save(ModuleManager manager) {
        saveToFile(manager, configPath);
    }

    public void load(ModuleManager manager) {
        if (!Files.exists(configPath)) {
            return;
        }
        loadFromFile(manager, configPath);
    }

    public List<String> listProfiles() {
        ensureBuiltInProfiles();
        List<String> names = new ArrayList<>();
        if (!Files.exists(profilesDir)) return names;
        try (Stream<Path> s = Files.list(profilesDir)) {
            s.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
                String fn = p.getFileName().toString();
                names.add(fn.substring(0, fn.length() - 5));
            });
        } catch (IOException e) {
            TalenClient.LOGGER.error("Failed to list profiles", e);
        }
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    public boolean saveProfile(String rawName, ModuleManager manager) {
        String safe = sanitizeName(rawName);
        if (safe.isEmpty()) return false;
        try {
            Files.createDirectories(profilesDir);
            Path target = profilesDir.resolve(safe + ".json");
            saveToFile(manager, target);
            this.activeProfile = safe;
            save(manager);
            return true;
        } catch (Exception e) {
            TalenClient.LOGGER.error("Failed to save profile " + safe, e);
            return false;
        }
    }

    public boolean loadProfile(String name, ModuleManager manager) {
        String safe = sanitizeName(name);
        Path target = profilesDir.resolve(safe + ".json");
        if (!Files.exists(target)) return false;
        loadFromFile(manager, target);
        this.activeProfile = safe;
        save(manager);
        return true;
    }

    public boolean deleteProfile(String name) {
        String safe = sanitizeName(name);
        if (safe.equalsIgnoreCase("HazeBox_Elytra_PvP") || safe.equalsIgnoreCase("BruhhBox_Elytra_PvP") || safe.equalsIgnoreCase("Default")) {
            return false;
        }
        Path target = profilesDir.resolve(safe + ".json");
        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    private String sanitizeName(String raw) {
        if (raw == null) return "";
        return raw.trim().replaceAll("[^a-zA-Z0-9_\\- ]", "").replace(' ', '_');
    }

    private void saveToFile(ModuleManager manager, Path path) {
        JsonObject root = new JsonObject();
        root.addProperty("activeProfile", activeProfile);
        root.addProperty("lang", LangManager.getLang());
        if (TalenClient.getInstance() != null && TalenClient.getInstance().getCosmeticManager() != null) {
            root.addProperty("equippedCape", TalenClient.getInstance().getCosmeticManager().getEquippedCape());
            root.addProperty("equippedElytra", TalenClient.getInstance().getCosmeticManager().getEquippedElytra());
            root.addProperty("equippedAura", TalenClient.getInstance().getCosmeticManager().getEquippedAura());
            root.addProperty("equippedHat", TalenClient.getInstance().getCosmeticManager().getEquippedHat());
            root.addProperty("equippedPet", TalenClient.getInstance().getCosmeticManager().getEquippedPet());
            root.addProperty("equippedWings", TalenClient.getInstance().getCosmeticManager().getEquippedWings());
        }
        JsonObject modulesObj = new JsonObject();

        for (Module module : manager.getModules()) {
            JsonObject modJson = new JsonObject();
            modJson.addProperty("enabled", module.isEnabled());

            if (module instanceof HudModule hud) {
                modJson.addProperty("x", hud.getX());
                modJson.addProperty("y", hud.getY());
                modJson.addProperty("textColor", hud.getTextColor());
            }

            if (!module.getSettings().isEmpty()) {
                JsonObject settingsObj = new JsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    settingsObj.add(setting.getId(), setting.toJson());
                }
                modJson.add("settings", settingsObj);
            }

            modulesObj.add(module.getId(), modJson);
        }

        root.add("modules", modulesObj);

        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            TalenClient.LOGGER.error("Failed to write TalenClient config: " + path, e);
        }
    }

    private void loadFromFile(ModuleManager manager, Path path) {
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) return;

            JsonObject root = parsed.getAsJsonObject();
            if (root.has("activeProfile")) {
                this.activeProfile = root.get("activeProfile").getAsString();
            }
            if (root.has("lang")) {
                LangManager.setLang(root.get("lang").getAsString());
            }
            if (TalenClient.getInstance() != null && TalenClient.getInstance().getCosmeticManager() != null) {
                if (root.has("equippedCape")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedCape(root.get("equippedCape").getAsString());
                }
                if (root.has("equippedElytra")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedElytra(root.get("equippedElytra").getAsString());
                }
                if (root.has("equippedAura")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedAura(root.get("equippedAura").getAsString());
                }
                if (root.has("equippedHat")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedHat(root.get("equippedHat").getAsString());
                }
                if (root.has("equippedPet")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedPet(root.get("equippedPet").getAsString());
                }
                if (root.has("equippedWings")) {
                    TalenClient.getInstance().getCosmeticManager().setEquippedWings(root.get("equippedWings").getAsString());
                }
            }
            if (!root.has("modules") || !root.get("modules").isJsonObject()) return;
            JsonObject modulesObj = root.getAsJsonObject("modules");

            for (Module module : manager.getModules()) {
                if (!modulesObj.has(module.getId())) continue;
                JsonObject modJson = modulesObj.getAsJsonObject(module.getId());

                if (modJson.has("enabled")) {
                    module.setEnabled(modJson.get("enabled").getAsBoolean());
                }

                if (module instanceof HudModule hud) {
                    if (modJson.has("x")) hud.setX(modJson.get("x").getAsFloat());
                    if (modJson.has("y")) hud.setY(modJson.get("y").getAsFloat());
                    if (modJson.has("textColor")) hud.setTextColor(modJson.get("textColor").getAsInt());
                }

                if (modJson.has("settings") && modJson.get("settings").isJsonObject()) {
                    JsonObject settingsObj = modJson.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (settingsObj.has(setting.getId())) {
                            setting.fromJson(settingsObj.get(setting.getId()));
                        }
                    }
                }
            }
        } catch (Exception e) {
            TalenClient.LOGGER.error("Failed to load TalenClient config: " + path, e);
        }
    }

    private void ensureBuiltInProfiles() {
        try {
            Files.createDirectories(profilesDir);

            // Built-in HazeBox.fit Elytra PvP Pro Config
            Path hazebox = profilesDir.resolve("HazeBox_Elytra_PvP.json");
            if (!Files.exists(hazebox)) {
                Files.writeString(hazebox, buildHazeBoxPresetJson(), StandardCharsets.UTF_8);
            }

            // Built-in BruhhBox.eu Elytra PvP + VIP Mine Timer Config
            Path bruhhbox = profilesDir.resolve("BruhhBox_Elytra_PvP.json");
            if (!Files.exists(bruhhbox)) {
                Files.writeString(bruhhbox, buildBruhhBoxPresetJson(), StandardCharsets.UTF_8);
            }

            // Built-in Clean Default Config
            Path def = profilesDir.resolve("Default.json");
            if (!Files.exists(def)) {
                Files.writeString(def, buildDefaultPresetJson(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            TalenClient.LOGGER.warn("Failed to create built-in profiles", e);
        }
    }

    private String buildHazeBoxPresetJson() {
        return """
                {
                  "activeProfile": "HazeBox_Elytra_PvP",
                  "modules": {
                    "fps": {
                      "enabled": true,
                      "x": 8.0,
                      "y": 8.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 }
                    },
                    "ping": {
                      "enabled": true,
                      "x": 8.0,
                      "y": 26.0,
                      "textColor": 14703147,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 }
                    },
                    "cps": {
                      "enabled": true,
                      "x": 8.0,
                      "y": 44.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9, "show_rc": true }
                    },
                    "coords": {
                      "enabled": true,
                      "x": 8.0,
                      "y": 64.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.8, "direction": true }
                    },
                    "armor": {
                      "enabled": true,
                      "x": 8.0,
                      "y": 118.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 }
                    },
                    "keystrokes": {
                      "enabled": false,
                      "x": 8.0,
                      "y": 210.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9, "mouse": true, "space": true }
                    },
                    "clock": {
                      "enabled": false,
                      "x": 80.0,
                      "y": 8.0,
                      "textColor": 15921906,
                      "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 }
                    },
                    "fpsboost": {
                      "enabled": true,
                      "settings": { "max_fps": true, "crisp_pixel": true, "no_fog": true }
                    },
                    "borderless": {
                      "enabled": true
                    },
                    "togglesprint": {
                      "enabled": true
                    },
                    "zoom": {
                      "enabled": true,
                      "settings": { "fov_divisor": 4.0, "smooth": true }
                    },
                    "fov": {
                      "enabled": true,
                      "settings": { "custom_fov": 100.0, "no_dynamic": true }
                    },
                    "viewmodel": {
                      "enabled": true,
                      "settings": {
                        "main_x": 0.15,
                        "main_y": -0.15,
                        "main_z": -0.15,
                        "off_x": -0.15,
                        "off_y": -0.15,
                        "hand_scale": 0.75,
                        "show_offhand": false
                      }
                    },
                    "fullbright": {
                      "enabled": true
                    }
                  }
                }
                """;
    }

    private String buildBruhhBoxPresetJson() {
        return """
                {
                  "activeProfile": "BruhhBox_Elytra_PvP",
                  "modules": {
                    "fps": { "enabled": true, "x": 8.0, "y": 8.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 } },
                    "ping": { "enabled": true, "x": 8.0, "y": 26.0, "textColor": 14703147, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 } },
                    "cps": { "enabled": true, "x": 8.0, "y": 44.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9, "show_rc": true } },
                    "speed": { "enabled": true, "x": 8.0, "y": 62.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 } },
                    "armor": { "enabled": true, "x": 8.0, "y": 86.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 } },
                    "potions": { "enabled": true, "x": 8.0, "y": 176.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 0.9 } },
                    "minetimer": { "enabled": true, "x": 165.0, "y": 8.0, "textColor": 16766720, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0, "interval_min": 5.0, "alert_sec": 10.0, "sound": true } },
                    "fpsboost": { "enabled": true, "settings": { "max_fps": true, "crisp_pixel": true, "no_fog": true } },
                    "borderless": { "enabled": true },
                    "togglesprint": { "enabled": true },
                    "rearview": { "enabled": true },
                    "zoom": { "enabled": true, "settings": { "fov_divisor": 4.0, "smooth": true } },
                    "fov": { "enabled": true, "settings": { "custom_fov": 100.0, "no_dynamic": true } },
                    "viewmodel": { "enabled": true, "settings": { "main_x": 0.14, "main_y": -0.14, "main_z": -0.14, "off_x": -0.14, "off_y": -0.14, "hand_scale": 0.78, "show_offhand": false } },
                    "fullbright": { "enabled": true }
                  }
                }
                """;
    }

    private String buildDefaultPresetJson() {
        return """
                {
                  "activeProfile": "Default",
                  "modules": {
                    "fps": { "enabled": true, "x": 8.0, "y": 8.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 } },
                    "cps": { "enabled": true, "x": 8.0, "y": 30.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0, "show_rc": true } },
                    "ping": { "enabled": true, "x": 8.0, "y": 52.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 } },
                    "coords": { "enabled": true, "x": 8.0, "y": 76.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0, "direction": true } },
                    "keystrokes": { "enabled": true, "x": 8.0, "y": 134.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0, "mouse": true, "space": true } },
                    "armor": { "enabled": false, "x": 8.0, "y": 224.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 } },
                    "clock": { "enabled": false, "x": 80.0, "y": 8.0, "textColor": 15921906, "settings": { "background": true, "chroma": false, "shadow": true, "scale": 1.0 } },
                    "fpsboost": { "enabled": true, "settings": { "max_fps": true, "crisp_pixel": true, "no_fog": true } },
                    "borderless": { "enabled": true },
                    "togglesprint": { "enabled": true },
                    "zoom": { "enabled": true, "settings": { "fov_divisor": 4.0, "smooth": true } },
                    "fov": { "enabled": false, "settings": { "custom_fov": 90.0, "no_dynamic": true } },
                    "viewmodel": { "enabled": false, "settings": { "main_x": 0.0, "main_y": 0.0, "main_z": 0.0, "off_x": 0.0, "off_y": 0.0, "hand_scale": 1.0, "show_offhand": true } },
                    "fullbright": { "enabled": false }
                  }
                }
                """;
    }
}
