package com.talenclient.module;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean requiresPlus;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String id, String name, String description, Category category, boolean defaultEnabled) {
        this(id, name, description, category, defaultEnabled, false);
    }

    protected Module(String id, String name, String description, Category category, boolean defaultEnabled, boolean requiresPlus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.requiresPlus = requiresPlus;
        this.enabled = defaultEnabled;
    }

    public boolean isRequiresPlus() {
        return requiresPlus;
    }

    protected <T extends Setting<?>> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
