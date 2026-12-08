package com.sevenix.client.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WaypointManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path WAYPOINTS_PATH = FabricLoader.getInstance().getConfigDir().resolve("sevenix/waypoints.json");

    public static final List<Waypoint> WAYPOINTS = new ArrayList<>();
    public static int lastDeathX, lastDeathY, lastDeathZ;
    public static boolean hasDeathCoords = false;

    private WaypointManager() {}

    public static class Waypoint {
        public String name;
        public int x, y, z;
        public int color;

        public Waypoint(String name, int x, int y, int z, int color) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color;
        }
    }

    public static void recordDeath(int x, int y, int z) {
        lastDeathX = x;
        lastDeathY = y;
        lastDeathZ = z;
        hasDeathCoords = true;
    }

    public static void addWaypoint(String name, int x, int y, int z, int color) {
        WAYPOINTS.add(new Waypoint(name, x, y, z, color));
        save();
    }

    public static void load() {
        if (!Files.exists(WAYPOINTS_PATH)) return;
        try {
            List<Waypoint> list = GSON.fromJson(Files.readString(WAYPOINTS_PATH), new TypeToken<List<Waypoint>>() {}.getType());
            if (list != null) {
                WAYPOINTS.clear();
                WAYPOINTS.addAll(list);
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Files.createDirectories(WAYPOINTS_PATH.getParent());
            Files.writeString(WAYPOINTS_PATH, GSON.toJson(WAYPOINTS));
        } catch (Exception ignored) {}
    }
}
