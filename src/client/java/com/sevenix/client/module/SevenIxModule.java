package com.sevenix.client.module;

import net.minecraft.client.MinecraftClient;

import java.awt.Color;
import java.util.List;

public class SevenIxModule {
    public static final List<String> COLOR_NAMES = List.of(
            "Crimson", "Blood Red", "Cyan", "Gold", "Emerald", "Purple", "White", "Chroma"
    );

    private final String id;
    private final String name;
    private final Category category;
    private final String description;
    private boolean enabled;
    private int hudX;
    private int hudY;
    private int keyCode = -1;

    // Independent per-module HUD customization
    private float scale = 1.0f;
    private String colorName = "Crimson";
    private boolean showBackground = true;
    private boolean favorite = false;
    private boolean expanded = false;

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

    public float getScale() { return scale; }
    public void setScale(float scale) { this.scale = Math.max(0.5f, Math.min(2.0f, Math.round(scale * 10f) / 10f)); }
    public String getColorName() { return colorName; }
    public void setColorName(String colorName) { this.colorName = colorName != null ? colorName : "Crimson"; }
    public void cycleColor() {
        int idx = COLOR_NAMES.indexOf(this.colorName);
        this.colorName = COLOR_NAMES.get((idx + 1) % COLOR_NAMES.size());
    }
    public boolean isShowBackground() { return showBackground; }
    public void setShowBackground(boolean showBackground) { this.showBackground = showBackground; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }

    public int getColorInt() {
        return switch (colorName) {
            case "Blood Red" -> 0xFFB91C1C;
            case "Cyan" -> 0xFF38BDF8;
            case "Gold" -> 0xFFFACC15;
            case "Emerald" -> 0xFF22C55E;
            case "Purple" -> 0xFFA855F7;
            case "White" -> 0xFFFFFFFF;
            case "Chroma" -> {
                float hue = (System.currentTimeMillis() % 4000L) / 4000.0f;
                yield 0xFF000000 | (Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0x00FFFFFF);
            }
            default -> 0xFFEF4444;
        };
    }

    public void onTick(MinecraftClient client) {}
}
