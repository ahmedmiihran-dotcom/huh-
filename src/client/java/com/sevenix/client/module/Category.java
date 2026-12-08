package com.sevenix.client.module;

public enum Category {
    PVP_COMBAT("PvP Combat"),
    MOVEMENT_CAMERA("Movement & Camera"),
    HUD_INFO("HUD & Information"),
    INVENTORY_EQUIPMENT("Inventory & Equipment"),
    WORLD_VISUALS("World & Visuals"),
    PLAYER_ENEMY("Player & Enemy Info"),
    CUSTOMIZATION_PERF("Client & Performance");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
