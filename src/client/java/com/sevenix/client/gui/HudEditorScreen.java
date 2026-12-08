package com.sevenix.client.gui;

import com.sevenix.client.config.ProfileManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private static final List<String> WIDGET_IDS = List.of(
            "info_stack", "keystrokes", "minimap", "compass", "target_hud", "movement_hud", "armor_hud"
    );
    private static final List<String> COLOR_NAMES = List.of(
            "Crimson", "Blood Red", "Cyan", "Gold", "Emerald", "Purple", "White", "Chroma"
    );
    private int selectedIdx = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("7ix HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Widget selector
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Widget: " + WIDGET_IDS.get(selectedIdx)), b -> {
            selectedIdx = (selectedIdx + 1) % WIDGET_IDS.size();
            this.init();
        }).dimensions(cx - 105, cy - 68, 210, 20).build());

        // Move buttons
        this.addDrawableChild(ButtonWidget.builder(Text.literal("↑ Up"), b -> nudge(0, -10))
                .dimensions(cx - 35, cy - 42, 70, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Left"), b -> nudge(-10, 0))
                .dimensions(cx - 105, cy - 18, 65, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Right →"), b -> nudge(10, 0))
                .dimensions(cx + 40, cy - 18, 65, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("↓ Down"), b -> nudge(0, 10))
                .dimensions(cx - 35, cy - 18, 70, 20).build());

        // Scale - / +
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Scale -"), b -> {
            ProfileManager.hudScale = Math.max(0.5f, Math.round((ProfileManager.hudScale - 0.1f) * 10f) / 10f);
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        }).dimensions(cx - 105, cy + 12, 65, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal(String.format("%.1fx", ProfileManager.hudScale)), b -> {})
                .dimensions(cx - 35, cy + 12, 70, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Scale +"), b -> {
            ProfileManager.hudScale = Math.min(2.0f, Math.round((ProfileManager.hudScale + 0.1f) * 10f) / 10f);
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        }).dimensions(cx + 40, cy + 12, 65, 20).build());

        // Removable Background Toggle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("HUD Background: " + (ProfileManager.hudBackground ? "ON" : "OFF")),
                b -> {
                    ProfileManager.hudBackground = !ProfileManager.hudBackground;
                    ProfileManager.saveProfile(ProfileManager.activeProfile);
                    this.init();
                }
        ).dimensions(cx - 105, cy + 38, 210, 20).build());

        // Color Cycle
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("HUD Color: " + ProfileManager.hudColorName),
                b -> {
                    int idx = (COLOR_NAMES.indexOf(ProfileManager.hudColorName) + 1) % COLOR_NAMES.size();
                    ProfileManager.hudColorName = COLOR_NAMES.get(idx);
                    ProfileManager.saveProfile(ProfileManager.activeProfile);
                    this.init();
                }
        ).dimensions(cx - 105, cy + 62, 210, 20).build());

        // Reset & Done
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            ProfileManager.resetHudPositions();
            ProfileManager.hudScale = 1.0f;
            ProfileManager.hudBackground = true;
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        }).dimensions(cx - 105, cy + 90, 98, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save & Back"), b -> this.close())
                .dimensions(cx + 7, cy + 90, 98, 20).build());
    }

    private void nudge(int dx, int dy) {
        String id = WIDGET_IDS.get(selectedIdx);
        int[] cur = ProfileManager.getHudPos(id, 10, 10);
        ProfileManager.setHudPos(id, cur[0] + dx, cur[1] + dy);
        ProfileManager.saveProfile(ProfileManager.activeProfile);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x90070609);
        int accent = ProfileManager.getHudColor();

        // Preview boxes for all HUD widgets
        String selectedId = WIDGET_IDS.get(selectedIdx);
        for (String id : WIDGET_IDS) {
            int[] pos = ProfileManager.getHudPos(id, 10, 10);
            int px = (int) (pos[0] * ProfileManager.hudScale);
            int py = (int) (pos[1] * ProfileManager.hudScale);
            int pw = (int) (80 * ProfileManager.hudScale);
            int ph = (int) (24 * ProfileManager.hudScale);
            boolean sel = id.equals(selectedId);
            context.fill(px, py, px + pw, py + ph, sel ? 0x90450A0A : 0x6018181B);
            int border = sel ? accent : 0x80FFFFFF;
            context.fill(px, py, px + pw, py + 1, border);
            context.fill(px, py + ph - 1, px + pw, py + ph, border);
            context.drawTextWithShadow(this.textRenderer, id, px + 4, py + 7, sel ? accent : 0xFFCBD5E1);
        }

        // Center control box
        int cx = this.width / 2;
        int cy = this.height / 2;
        context.fill(cx - 118, cy - 92, cx + 118, cy + 120, 0xE60E090C);
        context.fill(cx - 118, cy - 92, cx + 118, cy - 90, accent);
        context.drawCenteredTextWithShadow(this.textRenderer, "7ix HUD Editor", cx, cy - 83, accent);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ProfileManager.saveProfile(ProfileManager.activeProfile);
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
