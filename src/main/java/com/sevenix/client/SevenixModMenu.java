package com.sevenix.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class SevenixModMenu extends Screen {
    private static final int RED = 0xFFE02B3B;
    private static final int PANEL = 0xF0181114;
    private static final int PANEL_ALT = 0xFF24171C;
    private static final int TEXT = 0xFFF5EDEF;
    private static final int MUTED = 0xFFB99FA6;
    private final List<ClientModule> modules = new ArrayList<>();
    private String category = "All";
    private int scroll;

    public SevenixModMenu() {
        super(Component.literal("7ix Client"));
        modules.add(new ClientModule("Keystrokes", "HUD", "Display movement and mouse keys", true));
        modules.add(new ClientModule("CPS Counter", "HUD", "Track left and right clicks", true));
        modules.add(new ClientModule("FPS Counter", "HUD", "Show current frame rate", true));
        modules.add(new ClientModule("Ping Display", "HUD", "Show connection latency", true));
        modules.add(new ClientModule("Coordinates", "HUD", "Show player coordinates", false));
        modules.add(new ClientModule("Armor Status", "PvP", "Display equipped armor durability", false));
        modules.add(new ClientModule("Potion HUD", "PvP", "Display active potion effects", false));
        modules.add(new ClientModule("Combo Counter", "PvP", "Track consecutive hits", false));
        modules.add(new ClientModule("Scoreboard Customizer", "Visual", "Client-side scoreboard styling", false));
        modules.add(new ClientModule("Custom Crosshair", "Visual", "Configure a custom crosshair", false));
        modules.add(new ClientModule("Fog Controls", "Visual", "Client-side fog options", false));
        modules.add(new ClientModule("Item Physics", "Visual", "Enhanced dropped-item presentation", false));
        modules.add(new ClientModule("HUD Editor", "Utility", "Framework for positioning HUD widgets", false));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int w = width, h = height;
        g.fill(0, 0, w, h, 0xA9000000);
        // Layered translucent panels provide a dark, glass-like menu. True Gaussian blur needs a dedicated shader pass.
        int left = Math.max(18, (w - 760) / 2);
        int top = Math.max(18, (h - 500) / 2);
        int right = Math.min(w - 18, left + 760);
        int bottom = Math.min(h - 18, top + 500);
        g.fill(left, top, right, bottom, PANEL);
        g.fill(left, top, right, top + 3, RED);
        g.fill(left, top, left + 176, bottom, 0xFF120D10);
        g.fill(left + 175, top, left + 177, bottom, 0xFF49212B);

        g.drawString(font, "7IX CLIENT", left + 20, top + 20, RED, false);
        g.drawString(font, "BLOOD FANTASY  /  MOD MENU", left + 20, top + 39, MUTED, false);
        g.drawString(font, "RIGHT SHIFT  •  ESC TO CLOSE", right - 190, top + 25, MUTED, false);

        String[] cats = {"All", "HUD", "PvP", "Visual", "Utility"};
        int cy = top + 82;
        for (String c : cats) {
            boolean selected = category.equals(c);
            int y = cy;
            if (selected) g.fill(left + 12, y - 5, left + 162, y + 17, 0xFF49202B);
            g.drawString(font, (selected ? "» " : "  ") + c, left + 24, y, selected ? 0xFFFFDDE2 : MUTED, false);
            cy += 31;
        }
        g.drawString(font, "13 MODULES", left + 20, bottom - 28, MUTED, false);

        int contentLeft = left + 198;
        int contentRight = right - 20;
        g.drawString(font, category.equals("All") ? "CLIENT MODULES" : category.toUpperCase() + " MODULES", contentLeft, top + 75, TEXT, false);
        g.drawString(font, "Click a card to toggle • More settings coming", contentLeft, top + 92, MUTED, false);

        int rowY = top + 122 - scroll;
        for (ClientModule module : modules) {
            if (!category.equals("All") && !module.category().equals(category)) continue;
            if (rowY > top + 110 && rowY < bottom - 12) {
                boolean hover = mouseX >= contentLeft && mouseX <= contentRight && mouseY >= rowY && mouseY <= rowY + 54;
                g.fill(contentLeft, rowY, contentRight, rowY + 54, hover ? 0xFF352027 : PANEL_ALT);
                g.fill(contentLeft, rowY, contentLeft + 2, rowY + 54, module.enabled() ? RED : 0xFF59464C);
                g.drawString(font, module.name(), contentLeft + 12, rowY + 11, TEXT, false);
                g.drawString(font, module.description(), contentLeft + 12, rowY + 29, MUTED, false);
                int pill = module.enabled() ? 0xFF6E1828 : 0xFF44383C;
                g.fill(contentRight - 64, rowY + 17, contentRight - 12, rowY + 37, pill);
                g.drawCenteredString(font, module.enabled() ? "ON" : "OFF", contentRight - 38, rowY + 23, TEXT);
            }
            rowY += 62;
        }
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int left = Math.max(18, (width - 760) / 2);
        int top = Math.max(18, (height - 500) / 2);
        int cy = top + 77;
        String[] cats = {"All", "HUD", "PvP", "Visual", "Utility"};
        for (String c : cats) {
            if (mouseX >= left + 10 && mouseX <= left + 170 && mouseY >= cy - 5 && mouseY <= cy + 20) {
                category = c;
                scroll = 0;
                return true;
            }
            cy += 31;
        }
        int contentLeft = left + 198;
        int contentRight = Math.min(width - 18, left + 760) - 20;
        int rowY = top + 122 - scroll;
        for (ClientModule module : modules) {
            if (!category.equals("All") && !module.category().equals(category)) continue;
            if (mouseX >= contentLeft && mouseX <= contentRight && mouseY >= rowY && mouseY <= rowY + 54) {
                module.toggle();
                return true;
            }
            rowY += 62;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(500, scroll - (int) (verticalAmount * 42)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(null); }

    @Override
    public boolean isPauseScreen() { return false; }
}
