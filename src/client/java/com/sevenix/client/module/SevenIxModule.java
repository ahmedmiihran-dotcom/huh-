package com.sevenix.client.module;

import net.minecraft.client.MinecraftClient;

public class SevenIxModule {
    private final String id;
    private final String name;
    private final Category category;
    private final String description;
    private boolean enabled;
    private int hudX;
    private int hudY;
    private int keyCode = -1;

    public SevenIxModule(String id, String name, Category category, String description, boolean defaultEnabled, int hudX, int hudY) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = defaultEnabled;
        this.hudX = hudX;
        this.hudY = hudY;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }
    public int getHudX() { return hudX; }
    public int getHudY() { return hudY; }
    public void setHudPos(int x, int y) { this.hudX = x; this.hudY = y; }
    public int getKeyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }

    public void onTick(MinecraftClient client) {}
}
