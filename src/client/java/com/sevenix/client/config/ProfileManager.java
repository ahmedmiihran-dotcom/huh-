package com.sevenix.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sevenix.client.SevenIxClient;
import com.sevenix.client.module.ModuleManager;
import com.sevenix.client.module.SevenIxModule;
import net.fabricmc.loader.api.FabricLoader;

import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PROFILE_DIR = FabricLoader.getInstance().getConfigDir().resolve("sevenix/profiles");

    public static String activeProfile = "default";
    public static String activeTheme = "Crimson Eclipse";
    public static boolean hudBackground = true;
    public static float hudScale = 1.0f;
    public static String hudColorName = "Crimson";
    public static final Map<String, int[]> HUD_POSITIONS = new LinkedHashMap<>();

    public static final Set<String> FRIENDS = new HashSet<>();
    public static final Set<String> ENEMIES = new HashSet<>();

    private ProfileManager() {}

    static {
        resetHudPositions();
    }

    public static void resetHudPositions() {
        HUD_POSITIONS.clear();
        HUD_POSITIONS.put("info_stack", new int[]{8, 8});
        HUD_POSITIONS.put("keystrokes", new int[]{340, 8});
        HUD_POSITIONS.put("minimap", new int[]{340, 92});
        HUD_POSITIONS.put("compass", new int[]{180, 6});
        HUD_POSITIONS.put("target_hud", new int[]{220, 160});
        HUD_POSITIONS.put("movement_hud", new int[]{8, 240});
        HUD_POSITIONS.put("armor_hud", new int[]{240, 240});
    }

    public static int[] getHudPos(String id, int defX, int defY) {
        return HUD_POSITIONS.getOrDefault(id, new int[]{defX, defY});
    }

    public static void setHudPos(String id, int x, int y) {
        HUD_POSITIONS.put(id, new int[]{Math.max(0, x), Math.max(0, y)});
    }

    public static class ProfileData {
        public String theme = "Crimson Eclipse";
        public boolean hudBackground = true;
        public float hudScale = 1.0f;
        public String hudColorName = "Crimson";
        public Map<String, int[]> hudPositions = new LinkedHashMap<>();
        public Map<String, ModuleState> modules = new LinkedHashMap<>();
        public Set<String> friends = new HashSet<>();
        public Set<String> enemies = new HashSet<>();
    }

    public static class ModuleState {
        public boolean enabled;
        public int x;
        public int y;
        public int keyCode;
        public float scale = 1.0f;
        public String colorName = "Crimson";
        public boolean showBackground = true;
        public boolean favorite = false;
    }

    public static void saveProfile(String name) {
        activeProfile = name;
        ProfileData data = new ProfileData();
        data.theme = activeTheme;
        data.hudBackground = hudBackground;
        data.hudScale = hudScale;
        data.hudColorName = hudColorName;
        data.hudPositions.putAll(HUD_POSITIONS);
        data.friends.addAll(FRIENDS);
        data.enemies.addAll(ENEMIES);
        for (SevenIxModule m : ModuleManager.getAll()) {
            ModuleState st = new ModuleState();
            st.enabled = m.isEnabled();
            st.x = m.getHudX();
            st.y = m.getHudY();
            st.keyCode = m.getKeyCode();
            st.scale = m.getScale();
            st.colorName = m.getColorName();
            st.showBackground = m.isShowBackground();
            st.favorite = m.isFavorite();
            data.modules.put(m.getId(), st);
        }
        try {
            Files.createDirectories(PROFILE_DIR);
            Files.writeString(PROFILE_DIR.resolve(name + ".json"), GSON.toJson(data));
        } catch (IOException e) {
            SevenIxClient.LOGGER.error("Failed to save 7ix profile {}", name, e);
        }
    }

    public static void loadProfile(String name) {
        activeProfile = name;
        Path path = PROFILE_DIR.resolve(name + ".json");
        if (!Files.exists(path)) {
            saveProfile(name);
            return;
        }
        try {
            ProfileData data = GSON.fromJson(Files.readString(path), ProfileData.class);
            if (data != null) {
                activeTheme = data.theme != null ? data.theme : "Crimson Eclipse";
                hudBackground = data.hudBackground;
                hudScale = data.hudScale > 0.3f ? data.hudScale : 1.0f;
                hudColorName = data.hudColorName != null ? data.hudColorName : "Crimson";
                if (data.hudPositions != null && !data.hudPositions.isEmpty()) {
                    HUD_POSITIONS.putAll(data.hudPositions);
                }
                FRIENDS.clear();
                if (data.friends != null) FRIENDS.addAll(data.friends);
                ENEMIES.clear();
                if (data.enemies != null) ENEMIES.addAll(data.enemies);
                if (data.modules != null) {
                    data.modules.forEach((id, st) -> {
                        SevenIxModule m = ModuleManager.get(id);
                        if (m != null) {
                            m.setEnabled(st.enabled);
                            m.setHudPos(st.x, st.y);
                            m.setKeyCode(st.keyCode);
                            m.setScale(st.scale > 0.3f ? st.scale : 1.0f);
                            m.setColorName(st.colorName != null ? st.colorName : "Crimson");
                            m.setShowBackground(st.showBackground);
                            m.setFavorite(st.favorite);
                        }
                    });
                }
            }
        } catch (Exception e) {
            SevenIxClient.LOGGER.warn("Failed to load 7ix profile {}", name, e);
        }
    }

    public static int getAccentColor() {
        return switch (activeTheme) {
            case "Midnight Cyan" -> 0xFF38BDF8;
            case "Obsidian Gold" -> 0xFFF59E0B;
            default -> 0xFFDC2626;
        };
    }

    public static int getHudColor() {
        return switch (hudColorName) {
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
}
