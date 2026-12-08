# 7ix Client (Minecraft Java Edition 1.21.11 — Fabric)

A full-featured, server-safe PvP HUD, utility, and customization client for **Minecraft Java Edition 1.21.11** (Fabric), featuring a custom gothic Title Screen UI.

## Keybinds (Default)
- **Right Shift**: Open **7ix ClickGUI** (Module Search, 7 Categories, Themes, Profiles, HUD Editor)
- **I**: Toggle Sprint
- **K**: Toggle Sneak
- **C**: Smooth Zoom
- **V**: Freelook
- **M**: World Map / Waypoints

## Categories Included (95+ Modules)
1. **PvP Combat** (CPS, Hit, Combo, Reach, Target HUD, Target Health, Armor Durability, Enemy Hurt Timer, Kill Counter, Kill Effects, Totem Pop Counter, Bow Charge, Projectile Trajectory, Critical Hit Indicator, Combat Timer, Hit Sound/Color/Crosshair/Attack Indicator Customizers, Damage Indicator)
2. **Movement & Camera** (Toggle Sprint, Toggle Sneak, Freelook, Zoom, Smooth Camera, Camera Perspective Toggle, Motion Blur, View Bobbing, Smooth Sneak, Better Jump, Custom FOV, Sprint Indicator, Speed Display, Jump Circle, No Camera Shake)
3. **HUD & Information** (Keystrokes, Mouse Strokes, FPS, Ping, Coordinates, Direction, Biome, Clock, Memory, Server Info, Potion Effects, Armor, Food, Durability, Totem HUD)
4. **Inventory & Equipment** (Inventory HUD, Shulker Box Preview, Item Physics, Inventory Search, Inventory Sorting, Quick Move, Hotbar Manager, Offhand Display, Totem/Arrow/Gapple/Pearl Counters, Equipment Comparison, Item Drop Notifications, Potion Preview)
5. **World & Visual Effects** (Minimap, World Map, Waypoint Manager, Death Coordinates, Custom Sky, Custom Fog, Weather Changer, Time Changer, Fullbright, No Fire/Pumpkin Overlay, No Hurt Cam, No View Bobbing, Custom Damage Particles, Custom Totem Animation)
6. **Player & Enemy Info** (Custom Nametags, Player Health Nametags, Distance Display, Friend/Enemy Markers, Team Color Indicators, Entity Hitbox Viewer, Entity Radar, Shield Status, Player Equipment Preview)
7. **Client Customization & Performance** (Custom ClickGUI, HUD Editor, Custom Fonts, Custom Themes, Module Search, Keybind Manager, Configuration Profiles, Screenshot Manager, FPS Optimizer, Chunk Loading Optimizer)

## Build Instructions
1. Extract this archive and open a terminal inside `7ix-client-1.21.11`.
2. Ensure **JDK 21** is installed.
3. Run `gradle build` (or open in **IntelliJ IDEA** and run the `build` Gradle task).
4. Copy `build/libs/7ix-client-1.0.0.jar` and **Fabric API 0.141.1+1.21.11** into `.minecraft/mods`.
