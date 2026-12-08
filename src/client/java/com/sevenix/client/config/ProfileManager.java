package com.sevenix.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sevenix.client.SevenIxClient;
import com.sevenix.client.module.ModuleManager;
import com.sevenix.client.module.SevenIxModule;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PROFILE_DIR = FabricLoader.getInstance().getConfigDir().resolve("sevenix/profiles");

    public static String activeProfile = "default";
    public static String activeTheme = "Crimson Eclipse"; // Matches blood-moon castle title UI
    public static final Set<String> FRIENDS = new HashSet<>();
    public static final Set<String> ENEMIES = new HashSet<>();

    private ProfileManager() {}

    public static class ProfileData {
        public String theme = "Crimson Eclipse";
        public Map<String, ModuleState> modules = new LinkedHashMap<>();
        public Set<String> friends = new HashSet<>();
        public Set<String> enemies = new HashSet<>();
    }

    public static class ModuleState {
        public boolean enabled;
        public int x;
        public int y;
        public int keyCode;
    }

    public static void saveProfile(String name) {
        activeProfile = name;
        ProfileData data = new ProfileData();
        data.theme = activeTheme;
        data.friends.addAll(FRIENDS);
        data.enemies.addAll(ENEMIES);
        for (SevenIxModule m : ModuleManager.getAll()) {
            ModuleState st = new ModuleState();
            st.enabled = m.isEnabled();
            st.x = m.getHudX();
            st.y = m.getHudY();
            st.keyCode = m.getKeyCode();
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
            default -> 0xFFDC2626; // Crimson Eclipse
        };
    }
}
