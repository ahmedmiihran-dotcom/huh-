package com.sevenix.client.module;

import com.sevenix.client.SevenIxClient;
import net.minecraft.client.MinecraftClient;

import java.util.*;
import java.util.stream.Collectors;

public final class ModuleManager {
    private static final Map<String, SevenIxModule> MODULES = new LinkedHashMap<>();

    public static double currentZoomScale = 1.0;
    public static boolean sprintToggled = true;
    public static boolean sneakToggled = false;
    public static float freelookYaw = 0f;
    public static float freelookPitch = 0f;
    public static boolean freelookActive = false;

    private ModuleManager() {}

    public static void init() {
        MODULES.clear();

        // 1. PvP Combat Features
        reg("pvp_combat_suite", "PvP Combat Suite", Category.PVP_COMBAT, "Master toggle for PvP combat overlays", true, 8, 50);
        reg("cps_counter", "CPS Counter", Category.PVP_COMBAT, "Real-time LMB & RMB clicks per second", true, 10, 110);
        reg("hit_counter", "Hit Counter", Category.PVP_COMBAT, "Counts total landed hits in session", true, 10, 126);
        reg("combo_counter", "Combo Counter", Category.PVP_COMBAT, "Tracks consecutive hits without taking damage", true, 10, 142);
        reg("damage_indicator", "Damage Indicator", Category.PVP_COMBAT, "Displays recent damage dealt", true, 10, 158);
        reg("hit_sound_customizer", "Hit Sound Customizer", Category.PVP_COMBAT, "Plays custom crisp sound on hit", false, 0, 0);
        reg("hit_color_effect", "Hit Color Effect", Category.PVP_COMBAT, "Customizes hurt flash tint", false, 0, 0);
        reg("crosshair_customizer", "Crosshair Customizer", Category.PVP_COMBAT, "Draws custom dynamic PvP crosshair", false, 0, 0);
        reg("attack_indicator_customizer", "Attack Indicator Customizer", Category.PVP_COMBAT, "Customizes cooldown attack indicator", false, 0, 0);
        reg("reach_display", "Reach Display", Category.PVP_COMBAT, "Shows exact distance of last hit in blocks", true, 10, 174);
        reg("target_hud", "Target HUD", Category.PVP_COMBAT, "Displays active target name, health, and timer", true, 220, 180);
        reg("target_health_display", "Target Health Display", Category.PVP_COMBAT, "Shows numeric HP & absorption on Target HUD", true, 0, 0);
        reg("armor_durability_display", "Armor Durability Display", Category.PVP_COMBAT, "Shows target/self armor durability", true, 0, 0);
        reg("enemy_hurt_timer", "Enemy Hurt Timer", Category.PVP_COMBAT, "Displays enemy invulnerability ticks", true, 0, 0);
        reg("kill_counter", "Kill Counter", Category.PVP_COMBAT, "Tracks player kills in current session", true, 10, 190);
        reg("kill_effects", "Kill Effects", Category.PVP_COMBAT, "Triggers visual/particle burst on kill", false, 0, 0);
        reg("totem_pop_counter", "Totem Pop Counter", Category.PVP_COMBAT, "Counts enemy Totem of Undying pops", true, 10, 206);
        reg("bow_charge_indicator", "Bow Charge Indicator", Category.PVP_COMBAT, "Shows bow draw percentage on HUD", true, 0, 0);
        reg("projectile_trajectory", "Projectile Trajectory", Category.PVP_COMBAT, "Previews bow/pearl/snowball arc", false, 0, 0);
        reg("critical_hit_indicator", "Critical Hit Indicator", Category.PVP_COMBAT, "Highlights when next strike is a crit", true, 0, 0);
        reg("combat_timer", "Combat Timer", Category.PVP_COMBAT, "Countdown timer since last PvP hit", true, 10, 222);

        // 2. Movement and Camera
        reg("toggle_sprint", "Toggle Sprint", Category.MOVEMENT_CAMERA, "Holds sprint automatically (I)", true, 8, 260);
        reg("toggle_sneak", "Toggle Sneak", Category.MOVEMENT_CAMERA, "Holds sneak automatically (K)", false, 8, 274);
        reg("freelook", "Freelook", Category.MOVEMENT_CAMERA, "Rotate camera freely without turning body (V)", true, 0, 0);
        reg("zoom", "Zoom", Category.MOVEMENT_CAMERA, "Smooth OptiFine-style zoom (C)", true, 0, 0);
        reg("smooth_camera", "Smooth Camera", Category.MOVEMENT_CAMERA, "Cinematic smooth mouse interpolation", false, 0, 0);
        reg("camera_perspective_toggle", "Camera Perspective Toggle", Category.MOVEMENT_CAMERA, "Quick-toggle third-person camera", false, 0, 0);
        reg("motion_blur_toggle", "Motion Blur Toggle", Category.MOVEMENT_CAMERA, "Subtle directional motion blur hook", false, 0, 0);
        reg("view_bobbing_toggle", "View Bobbing Toggle", Category.MOVEMENT_CAMERA, "Quick-toggle hand/camera bobbing", true, 0, 0);
        reg("smooth_sneak_animation", "Smooth Sneak Animation", Category.MOVEMENT_CAMERA, "Interpolates eye height smoothly on sneak", true, 0, 0);
        reg("better_jump_animation", "Better Jump Animation", Category.MOVEMENT_CAMERA, "Smooth jump feedback animation", false, 0, 0);
        reg("custom_fov", "Custom FOV", Category.MOVEMENT_CAMERA, "Overrides base FOV without sprint stretch", false, 0, 0);
        reg("sprint_indicator", "Sprint Indicator", Category.MOVEMENT_CAMERA, "Displays sprint/sneak state on HUD", true, 8, 260);
        reg("speed_display", "Speed Display", Category.MOVEMENT_CAMERA, "Displays movement speed in blocks/sec", true, 8, 244);
        reg("jump_circle", "Jump Circle", Category.MOVEMENT_CAMERA, "Renders ring effect under feet on jump", false, 0, 0);
        reg("no_camera_shake", "No Camera Shake", Category.MOVEMENT_CAMERA, "Disables explosion & hurt camera shake", true, 0, 0);

        // 3. HUD and Information
        reg("keystrokes_hud", "Keystrokes HUD", Category.HUD_INFO, "WASD, LMB, RMB, and Spacebar overlay", true, 340, 8);
        reg("mouse_strokes_hud", "Mouse Strokes HUD", Category.HUD_INFO, "Live mouse movement vector indicator", false, 340, 98);
        reg("fps_counter", "FPS Counter", Category.HUD_INFO, "Current frames per second", true, 8, 8);
        reg("ping_display", "Ping Display", Category.HUD_INFO, "Server latency in milliseconds", true, 8, 20);
        reg("coordinates_hud", "Coordinates HUD", Category.HUD_INFO, "Current X, Y, Z coordinates", true, 8, 32);
        reg("direction_hud", "Direction HUD", Category.HUD_INFO, "Compass facing direction (N/NE/E...)", true, 160, 8);
        reg("biome_display", "Biome Display", Category.HUD_INFO, "Current biome name", true, 8, 44);
        reg("clock_hud", "Clock HUD", Category.HUD_INFO, "Real-world & in-game day time", true, 8, 56);
        reg("memory_display", "Memory Display", Category.HUD_INFO, "JVM RAM usage percentage", false, 8, 68);
        reg("server_info_hud", "Server Information HUD", Category.HUD_INFO, "Connected server IP & TPS estimate", false, 8, 80);
        reg("potion_effects_hud", "Potion Effects HUD", Category.HUD_INFO, "Active status effects & timers", true, 8, 92);
        reg("armor_hud", "Armor HUD", Category.HUD_INFO, "Equipped armor icons & durability", true, 280, 240);
        reg("food_hud", "Food HUD", Category.HUD_INFO, "Saturation & hunger overlay", false, 0, 0);
        reg("durability_hud", "Durability HUD", Category.HUD_INFO, "Held item remaining durability", true, 0, 0);
        reg("totem_hud", "Totem HUD", Category.HUD_INFO, "Totem count badge near crosshair/hotbar", true, 0, 0);

        // 4. Inventory and Equipment
        reg("inventory_hud", "Inventory HUD", Category.INVENTORY_EQUIPMENT, "Translucent mini-inventory overlay", false, 10, 180);
        reg("shulker_box_preview", "Shulker Box Preview", Category.INVENTORY_EQUIPMENT, "Tooltip grid preview for Shulker Boxes", true, 0, 0);
        reg("item_physics", "Item Physics", Category.INVENTORY_EQUIPMENT, "Dropped items lie flat on blocks", false, 0, 0);
        reg("inventory_search", "Inventory Search", Category.INVENTORY_EQUIPMENT, "Search bar filter in inventory screens", false, 0, 0);
        reg("inventory_sorting", "Inventory Sorting", Category.INVENTORY_EQUIPMENT, "One-click inventory & chest sort", false, 0, 0);
        reg("quick_move_items", "Quick Move Items", Category.INVENTORY_EQUIPMENT, "Shift-drag quick item transfer", false, 0, 0);
        reg("hotbar_manager", "Hotbar Manager", Category.INVENTORY_EQUIPMENT, "Save and swap hotbar presets", false, 0, 0);
        reg("offhand_display", "Offhand Display", Category.INVENTORY_EQUIPMENT, "Highlighted offhand item & count", true, 0, 0);
        reg("totem_counter", "Totem Counter", Category.INVENTORY_EQUIPMENT, "Counts Totems of Undying in inventory", true, 240, 260);
        reg("equipment_comparison", "Equipment Comparison", Category.INVENTORY_EQUIPMENT, "Shows stat delta in item tooltips", true, 0, 0);
        reg("item_drop_notifications", "Item Drop Notifications", Category.INVENTORY_EQUIPMENT, "Toast alert for rare item pickups", false, 0, 0);
        reg("potion_preview", "Potion Preview", Category.INVENTORY_EQUIPMENT, "Enhanced potion duration tooltips", true, 0, 0);
        reg("arrow_counter", "Arrow Counter", Category.INVENTORY_EQUIPMENT, "Counts all arrows in inventory", true, 240, 272);
        reg("golden_apple_counter", "Golden Apple Counter", Category.INVENTORY_EQUIPMENT, "Counts Gapples & Enchanted Gapples", true, 240, 284);
        reg("ender_pearl_counter", "Ender Pearl Counter", Category.INVENTORY_EQUIPMENT, "Counts Ender Pearls in inventory", true, 240, 296);

        // 5. World and Visual Effects
        reg("minimap", "Minimap", Category.WORLD_VISUALS, "Top-right radar & nearby entity minimap", true, 340, 110);
        reg("world_map", "World Map", Category.WORLD_VISUALS, "Fullscreen map & waypoint screen (M)", true, 0, 0);
        reg("waypoint_manager", "Waypoint Manager", Category.WORLD_VISUALS, "Save and render world waypoints", true, 0, 0);
        reg("death_coordinates", "Death Coordinates", Category.WORLD_VISUALS, "Auto-records and displays last death XYZ", true, 0, 0);
        reg("custom_sky", "Custom Sky", Category.WORLD_VISUALS, "Custom skybox tint & atmosphere", false, 0, 0);
        reg("custom_fog", "Custom Fog", Category.WORLD_VISUALS, "Adjust or clear world distance fog", false, 0, 0);
        reg("weather_changer", "Weather Changer", Category.WORLD_VISUALS, "Client-side clear/rain/thunder override", false, 0, 0);
        reg("time_changer", "Time Changer", Category.WORLD_VISUALS, "Client-side day/sunset/midnight time", false, 0, 0);
        reg("fullbright", "Fullbright", Category.WORLD_VISUALS, "Maximum gamma visibility in caves", true, 0, 0);
        reg("no_fire_overlay", "No Fire Overlay", Category.WORLD_VISUALS, "Lowers or hides burning screen overlay", true, 0, 0);
        reg("no_pumpkin_overlay", "No Pumpkin Overlay", Category.WORLD_VISUALS, "Removes carved pumpkin HUD blur", true, 0, 0);
        reg("no_hurt_camera", "No Hurt Camera", Category.WORLD_VISUALS, "Removes screen tilt when taking damage", true, 0, 0);
        reg("no_view_bobbing", "No View Bobbing", Category.WORLD_VISUALS, "Keeps crosshair steady while sprinting", false, 0, 0);
        reg("custom_damage_particles", "Custom Damage Particles", Category.WORLD_VISUALS, "Customizes crit/sharpness particle burst", false, 0, 0);
        reg("custom_totem_animation", "Custom Totem Animation", Category.WORLD_VISUALS, "Compact totem pop animation", false, 0, 0);

        // 6. Player and Enemy Information
        reg("custom_nametags", "Custom Nametags", Category.PLAYER_ENEMY, "Cleaner readable player nametags", true, 0, 0);
        reg("player_health_nametags", "Player Health Nametags", Category.PLAYER_ENEMY, "Shows HP next to player nametags", true, 0, 0);
        reg("player_distance_display", "Player Distance Display", Category.PLAYER_ENEMY, "Shows distance in meters on nametags", true, 0, 0);
        reg("friend_markers", "Friend Markers", Category.PLAYER_ENEMY, "Highlights saved friends in cyan/green", true, 0, 0);
        reg("enemy_markers", "Enemy Markers", Category.PLAYER_ENEMY, "Highlights marked rivals in crimson", true, 0, 0);
        reg("team_color_indicators", "Team Color Indicators", Category.PLAYER_ENEMY, "Colors HUD & tags by scoreboard team", true, 0, 0);
        reg("entity_hitbox_viewer", "Entity Hitbox Viewer", Category.PLAYER_ENEMY, "Clean customizable entity hitbox lines", false, 0, 0);
        reg("entity_radar", "Entity Radar", Category.PLAYER_ENEMY, "Plots nearby players/mobs on Minimap", true, 0, 0);
        reg("shield_status", "Shield Status", Category.PLAYER_ENEMY, "Indicates if target shield is raised/disabled", true, 0, 0);
        reg("player_equipment_preview", "Player Equipment Preview", Category.PLAYER_ENEMY, "Shows target held item & armor", true, 0, 0);

        // 7. Client Customization and Performance
        reg("custom_clickgui", "Custom ClickGUI", Category.CUSTOMIZATION_PERF, "Gothic 7ix Client menu (Right Shift)", true, 0, 0);
        reg("hud_editor", "HUD Editor", Category.CUSTOMIZATION_PERF, "Drag-and-drop HUD positioning mode", true, 0, 0);
        reg("custom_fonts", "Custom Fonts", Category.CUSTOMIZATION_PERF, "Smooth custom HUD typography", false, 0, 0);
        reg("custom_client_themes", "Custom Client Themes", Category.CUSTOMIZATION_PERF, "Crimson Eclipse, Blood Moon, & Cyan themes", true, 0, 0);
        reg("module_search", "Module Search", Category.CUSTOMIZATION_PERF, "Instant search bar in ClickGUI", true, 0, 0);
        reg("keybind_manager", "Keybind Manager", Category.CUSTOMIZATION_PERF, "Manage module & utility keybinds", true, 0, 0);
        reg("configuration_profiles", "Configuration Profiles", Category.CUSTOMIZATION_PERF, "Save & switch JSON config profiles", true, 0, 0);
        reg("screenshot_manager", "Screenshot Manager", Category.CUSTOMIZATION_PERF, "Quick-open and manage screenshots", true, 0, 0);
        reg("fps_optimizer", "FPS Optimizer", Category.CUSTOMIZATION_PERF, "Reduces redundant HUD & entity allocations", true, 0, 0);
        reg("chunk_loading_optimizer", "Chunk Loading Optimizer", Category.CUSTOMIZATION_PERF, "Smooths chunk frame pacing", true, 0, 0);
    }

    private static void reg(String id, String name, Category cat, String desc, boolean def, int x, int y) {
        MODULES.put(id, new SevenIxModule(id, name, cat, desc, def, x, y));
    }

    public static Collection<SevenIxModule> getAll() {
        return MODULES.values();
    }

    public static SevenIxModule get(String id) {
        return MODULES.get(id);
    }

    public static boolean isEnabled(String id) {
        SevenIxModule m = MODULES.get(id);
        return m != null && m.isEnabled();
    }

    public static List<SevenIxModule> getByCategory(Category category) {
        return MODULES.values().stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public static List<SevenIxModule> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) return new ArrayList<>(MODULES.values());
        return MODULES.values().stream()
                .filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(q)
                        || m.getDescription().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
    }

    public static void tickAll(MinecraftClient client) {
        // Toggle Sprint
        if (isEnabled("toggle_sprint")) {
            while (SevenIxClient.toggleSprintKey.wasPressed()) {
                sprintToggled = !sprintToggled;
            }
            if (sprintToggled && client.player != null
                    && client.options.forwardKey.isPressed()
                    && !client.player.isSneaking()
                    && !client.player.isUsingItem()) {
                client.player.setSprinting(true);
            }
        }

        // Toggle Sneak
        if (isEnabled("toggle_sneak")) {
            while (SevenIxClient.toggleSneakKey.wasPressed()) {
                sneakToggled = !sneakToggled;
            }
            if (client.player != null && sneakToggled) {
                client.options.sneakKey.setPressed(true);
            }
        }

        // Smooth Zoom
        boolean zoomHeld = isEnabled("zoom") && SevenIxClient.zoomKey.isPressed();
        double targetZoom = zoomHeld ? 0.25 : 1.0;
        currentZoomScale += (targetZoom - currentZoomScale) * 0.35;
        if (Math.abs(targetZoom - currentZoomScale) < 0.005) {
            currentZoomScale = targetZoom;
        }

        // Freelook
        freelookActive = isEnabled("freelook") && SevenIxClient.freelookKey.isPressed();
        if (!freelookActive && client.player != null) {
            freelookYaw = client.player.getYaw();
            freelookPitch = client.player.getPitch();
        }

        // Death Coordinates auto-capture
        if (isEnabled("death_coordinates") && client.player != null && client.player.isDead()) {
            com.sevenix.client.util.WaypointManager.recordDeath(
                    (int) client.player.getX(),
                    (int) client.player.getY(),
                    (int) client.player.getZ()
            );
        }
    }
}
