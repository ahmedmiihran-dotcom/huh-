# 7ix Client — Blood Fantasy (Fabric 1.21.11)

A client-side Fabric mod project for Minecraft Java 1.21.11. It starts a Badlion-inspired client UI with original 7ix branding.

## Included in this starter build

- Right Shift opens the 7ix module menu.
- Dark red / black Blood Fantasy interface.
- Category navigation: All, HUD, PvP, Visual, Utility.
- Search-ready module list structure and clickable ON/OFF module toggles.
- Scrollable module list.
- Initial module catalogue: Keystrokes, CPS Counter, FPS Counter, Ping Display, Coordinates, Armor Status, Potion HUD, Combo Counter, Scoreboard Customizer, Custom Crosshair, Fog Controls, Item Physics, HUD Editor.
- Fabric 1.21.11 project configuration using Java 21 and Mojang mappings.

## Build requirements

- Java 21 JDK
- Gradle 8.14 or newer (Gradle 9 may also work with the selected Loom version)
- Internet access for Gradle to download Minecraft and Fabric dependencies

Run from this folder:

```bash
gradle build
```

The remapped mod jar will be in `build/libs/` (the file without `-dev` in its name).

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Copy the built `7ix-client-1.0.0.jar` from `build/libs/` into `.minecraft/mods/`.
4. Launch the Fabric 1.21.11 profile and press **Right Shift** in-game.

## Important implementation notes

This ZIP is a source project, not a precompiled `.jar`. The module cards and toggles are a working UI foundation; most listed modules are catalogue placeholders and do not yet implement their gameplay/HUD behavior. The menu currently uses translucent layered panels, not a true Gaussian background blur. A real blur requires a dedicated render/shader integration. Main-menu replacement, animated panorama, draggable HUD widgets, settings persistence, and the actual module implementations are future development tasks.

The project uses original 7ix branding and does not include Badlion proprietary code, textures, or assets.
