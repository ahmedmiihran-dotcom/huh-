package com.sevenix.client.gui;

import com.sevenix.client.config.ProfileManager;
import com.sevenix.client.util.WaypointManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WorldMapScreen extends Screen {
    private final Screen parent;

    public WorldMapScreen(Screen parent) {
        super(Text.literal("7ix World Map & Waypoints"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("+ Add Waypoint Here"), b -> {
            if (this.client != null && this.client.player != null) {
                WaypointManager.addWaypoint(
                        "WP " + (WaypointManager.WAYPOINTS.size() + 1),
                        (int) this.client.player.getX(),
                        (int) this.client.player.getY(),
                        (int) this.client.player.getZ(),
                        ProfileManager.getAccentColor()
                );
            }
        }).dimensions(20, this.height - 32, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(this.width - 90, this.height - 32, 70, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xD80A0C12);
        int cx = this.width / 2;
        int cy = this.height / 2;
        int accent = ProfileManager.getAccentColor();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 14, accent);
        context.fill(cx - 160, cy - 110, cx + 160, cy + 110, 0xA0141821);
        context.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFFFFFFFF);

        int listY = 44;
        if (WaypointManager.hasDeathCoords) {
            context.drawTextWithShadow(this.textRenderer,
                    String.format("Last Death: %d, %d, %d", WaypointManager.lastDeathX, WaypointManager.lastDeathY, WaypointManager.lastDeathZ),
                    20, listY, 0xFFEF4444);
            listY += 14;
        }
        for (WaypointManager.Waypoint wp : WaypointManager.WAYPOINTS) {
            context.drawTextWithShadow(this.textRenderer,
                    String.format("%s (%d, %d, %d)", wp.name, wp.x, wp.y, wp.z),
                    20, listY, wp.color);
            listY += 12;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
