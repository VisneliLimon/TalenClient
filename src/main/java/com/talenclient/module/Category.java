package com.talenclient.module;

public enum Category {
    ALL("All Mods"),
    HUD("HUD"),
    RENDER("Visuals"),
    MOVEMENT("Movement"),
    STORE("Magaza"),
    FRIENDS("Arkadaslar"),
    CONFIGS("Configs");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
