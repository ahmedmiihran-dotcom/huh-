package com.sevenix.client.gui;

import com.sevenix.client.config.ProfileManager;
import com.sevenix.client.module.Category;
import com.sevenix.client.module.ModuleManager;
import com.sevenix.client.module.SevenIxModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.*;

public class ClickGuiScreen extends Screen {
    private final Screen parent;
    private Category selectedCategory = null; // null = All Mods
    private SevenIxModule editingModule = null; // non-null when gear ⚙ clicked
    private TextFieldWidget searchField;
    private int scrollOffset = 0;

    private record TabBtn(ButtonWidget widget, String label, Category cat, boolean isHud, boolean isProf) {}
    private record ModCard(ButtonWidget toggleBtn, ButtonWidget gearBtn, SevenIxModule mod, int x, int y, int w, int h) {}
    private record SettingBtn(ButtonWidget widget, String label, int color) {}

    private final List<ButtonWidget> dynamicWidgets = new ArrayList<>();
    private final List<TabBtn> tabButtons = new ArrayList<>();
    private final List<ModCard> modCards = new ArrayList<>();
    private final List<SettingBtn> settingButtons = new ArrayList<>();

    private int winX, winY, winW, winH;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("7ix Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        dynamicWidgets.clear();
        tabButtons.clear();
        modCards.clear();
        settingButtons.clear();

        winW = Math.min(this.width - 28, 560);
        winH = Math.min(this.height - 24, 330);
        winX = (this.width - winW) / 2;
        winY = (this.height - winH) / 2;

        // Top search bar (Badlion style)
        searchField = new TextFieldWidget(this.textRenderer, winX + winW - 148, winY + 10, 118, 18, Text.literal("Search..."));
        searchField.setPlaceholder(Text.literal("Search mods..."));
        searchField.setChangedListener(s -> {
            scrollOffset = 0;
            rebuildGrid();
        });
        this.addDrawableChild(searchField);

        // Top action tabs: HUD Editor & Profiles
        addTab(winX + 108, winY + 10, 62, 18, "Edit HUD", null, true, false, () -> {
            if (this.client != null) this.client.setScreen(new HudEditorScreen(this));
        });
        addTab(winX + 176, winY + 10, 74, 18, "Prof: " + ProfileManager.activeProfile, null, false, true, () -> {
            String next = ProfileManager.activeProfile.equals("default") ? "ranked" : "default";
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            ProfileManager.loadProfile(next);
            this.init();
        });

        // Close X
        addTab(winX + winW - 24, winY + 10, 16, 18, "✕", null, false, false, this::close);

        // Category filter pills row
        int cx = winX + 12;
        int cy = winY + 38;
        addTab(cx, cy, 34, 16, "All", null, false, false, () -> {
            selectedCategory = null;
            editingModule = null;
            scrollOffset = 0;
            this.init();
        });
        cx += 38;

        String[] shortCats = {"PvP", "Move", "HUD", "Inv", "World", "Player", "Client"};
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            Category c = cats[i];
            int w = this.textRenderer.getWidth(shortCats[i]) + 14;
            addTab(cx, cy, w, 16, shortCats[i], c, false, false, () -> {
                selectedCategory = c;
                editingModule = null;
                scrollOffset = 0;
                this.init();
            });
            cx += w + 4;
        }

        rebuildGrid();
    }

    private void addTab(int x, int y, int w, int h, String label, Category cat, boolean isHud, boolean isProf, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.empty(), btn -> action.run()).dimensions(x, y, w, h).build();
        b.setAlpha(0.0f);
        this.addDrawableChild(b);
        tabButtons.add(new TabBtn(b, label, cat, isHud, isProf));
    }

    private void rebuildGrid() {
        for (ButtonWidget w : dynamicWidgets) {
            this.remove(w);
        }
        dynamicWidgets.clear();
        modCards.clear();
        settingButtons.clear();

        if (editingModule != null) {
            buildModuleSettingsView(editingModule);
            return;
        }

        String q = searchField != null ? searchField.getText().trim() : "";
        List<SevenIxModule> list;
        if (!q.isEmpty()) {
            list = ModuleManager.search(q);
        } else if (selectedCategory == null) {
            list = new ArrayList<>(ModuleManager.getAll());
        } else {
            list = ModuleManager.getByCategory(selectedCategory);
        }

        int cols = 4;
        int pad = 8;
        int startX = winX + 12;
        int startY = winY + 64;
        int cardW = (winW - 24 - (cols - 1) * pad) / cols;
        int cardH = 66;
        int maxRows = Math.max(1, (winH - 76) / (cardH + pad));

        int startIdx = scrollOffset * cols;
        for (int i = 0; i < maxRows * cols && (startIdx + i) < list.size(); i++) {
            SevenIxModule mod = list.get(startIdx + i);
            int col = i % cols;
            int row = i / cols;
            int bx = startX + col * (cardW + pad);
            int by = startY + row * (cardH + pad);

            int halfW = cardW - 26;
            ButtonWidget togBtn = ButtonWidget.builder(Text.empty(), b -> {
                mod.toggle();
                ProfileManager.saveProfile(ProfileManager.activeProfile);
            }).dimensions(bx + 4, by + cardH - 18, halfW, 14).build();
            togBtn.setAlpha(0.0f);
            this.addDrawableChild(togBtn);
            dynamicWidgets.add(togBtn);

            ButtonWidget gearBtn = ButtonWidget.builder(Text.empty(), b -> {
                editingModule = mod;
                rebuildGrid();
            }).dimensions(bx + cardW - 20, by + cardH - 18, 16, 14).build();
            gearBtn.setAlpha(0.0f);
            this.addDrawableChild(gearBtn);
            dynamicWidgets.add(gearBtn);

            modCards.add(new ModCard(togBtn, gearBtn, mod, bx, by, cardW, cardH));
        }
    }

    private void buildModuleSettingsView(SevenIxModule mod) {
        int sx = winX + 24;
        int sy = winY + 72;

        addSettingBtn(sx, sy, 80, 20, "← Back to Mods", 0xFFE2E8F0, () -> {
            editingModule = null;
            rebuildGrid();
        });

        addSettingBtn(sx, sy + 32, 160, 22, "Enabled: " + (mod.isEnabled() ? "ON" : "OFF"),
                mod.isEnabled() ? 0xFFEF4444 : 0xFF94A3B8, () -> {
            mod.toggle();
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            rebuildGrid();
        });

        addSettingBtn(sx, sy + 64, 34, 22, "-", 0xFFE2E8F0, () -> {
            mod.setScale(mod.getScale() - 0.1f);
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            rebuildGrid();
        });
        addSettingBtn(sx + 38, sy + 64, 84, 22, String.format("Scale: %.1fx", mod.getScale()), 0xFFCBD5E1, () -> {});
        addSettingBtn(sx + 126, sy + 64, 34, 22, "+", 0xFFE2E8F0, () -> {
            mod.setScale(mod.getScale() + 0.1f);
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            rebuildGrid();
        });

        addSettingBtn(sx, sy + 96, 160, 22, "Color: " + mod.getColorName(), mod.getColorInt(), () -> {
            mod.cycleColor();
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            rebuildGrid();
        });

        addSettingBtn(sx, sy + 128, 160, 22, "Background: " + (mod.isShowBackground() ? "ON" : "OFF"),
                mod.isShowBackground() ? 0xFFEF4444 : 0xFF94A3B8, () -> {
            mod.setShowBackground(!mod.isShowBackground());
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            rebuildGrid();
        });
    }

    private void addSettingBtn(int x, int y, int w, int h, String label, int color, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.empty(), btn -> action.run()).dimensions(x, y, w, h).build();
        b.setAlpha(0.0f);
        this.addDrawableChild(b);
        dynamicWidgets.add(b);
        settingButtons.add(new SettingBtn(b, label, color));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (editingModule == null) {
            if (verticalAmount < 0) scrollOffset += 1;
            else if (verticalAmount > 0 && scrollOffset > 0) scrollOffset -= 1;
            rebuildGrid();
        }
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Clean Badlion-style overlay without blur
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Main Badlion-style dark charcoal window with 7ix Blood-Red accents
        drawRoundedRect(context, winX, winY, winW, winH, 6, 0xEC141418);
        drawRoundedRect(context, winX, winY, winW, 32, 6, 0xFF1C1C22);

        context.drawTextWithShadow(this.textRenderer, "7IX CLIENT", winX + 14, winY + 12, 0xFFEF4444);

        super.render(context, mouseX, mouseY, delta);

        // Top tabs & category pills
        for (TabBtn tb : tabButtons) {
            ButtonWidget b = tb.widget();
            int bx = b.getX(), by = b.getY(), bw = b.getWidth(), bh = b.getHeight();
            boolean active = (tb.label().equals("All") && selectedCategory == null)
                    || (tb.cat() != null && tb.cat() == selectedCategory);
            int fill = active ? 0xFFDC2626 : (b.isHovered() ? 0xFF2C2C34 : 0xFF222228);
            drawRoundedRect(context, bx, by, bw, bh, 3, fill);
            context.drawCenteredTextWithShadow(this.textRenderer, tb.label(), bx + bw / 2, by + (bh - 8) / 2,
                    active ? 0xFFFFFFFF : 0xFFCBD5E1);
        }

        if (editingModule != null) {
            context.drawTextWithShadow(this.textRenderer, editingModule.getName() + " Settings", winX + 24, winY + 108 - 54, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, editingModule.getDescription(), winX + 200, winY + 108, 0xFF94A3B8);
            for (SettingBtn sb : settingButtons) {
                ButtonWidget b = sb.widget();
                int bx = b.getX(), by = b.getY(), bw = b.getWidth(), bh = b.getHeight();
                drawRoundedRect(context, bx, by, bw, bh, 4, b.isHovered() ? 0xFF2D161A : 0xFF222228);
                context.drawCenteredTextWithShadow(this.textRenderer, sb.label(), bx + bw / 2, by + 7, sb.color());
            }
            return;
        }

        // Badlion-style 4-column Mod Cards
        for (ModCard card : modCards) {
            SevenIxModule mod = card.mod();
            boolean on = mod.isEnabled();
            drawRoundedRect(context, card.x(), card.y(), card.w(), card.h(), 4, 0xFF1E1E24);

            // Top icon & Mod Name
            String icon = switch (mod.getCategory()) {
                case PVP_COMBAT -> "⚔";
                case MOVEMENT_CAMERA -> "⚡";
                case HUD_INFO -> "▣";
                case INVENTORY_EQUIPMENT -> "★";
                case WORLD_VISUALS -> "☁";
                case PLAYER_ENEMY -> "👤";
                case CUSTOMIZATION_PERF -> "⚙";
            };
            context.drawCenteredTextWithShadow(this.textRenderer, icon, card.x() + card.w() / 2, card.y() + 8,
                    on ? 0xFFEF4444 : 0xFF94A3B8);

            String name = mod.getName();
            while (this.textRenderer.getWidth(name) > card.w() - 10 && name.length() > 4) {
                name = name.substring(0, name.length() - 4) + "...";
            }
            context.drawCenteredTextWithShadow(this.textRenderer, name, card.x() + card.w() / 2, card.y() + 24, 0xFFFFFFFF);

            // Bottom ON/OFF button (Blood-Red when ON)
            ButtonWidget tb = card.toggleBtn();
            int tFill = on ? (tb.isHovered() ? 0xFFEF4444 : 0xFFDC2626) : (tb.isHovered() ? 0xFF3A3A44 : 0xFF2C2C34);
            drawRoundedRect(context, tb.getX(), tb.getY(), tb.getWidth(), tb.getHeight(), 3, tFill);
            context.drawCenteredTextWithShadow(this.textRenderer, on ? "ON" : "OFF",
                    tb.getX() + tb.getWidth() / 2, tb.getY() + 3, 0xFFFFFFFF);

            // Bottom Gear ⚙ button
            ButtonWidget gb = card.gearBtn();
            drawRoundedRect(context, gb.getX(), gb.getY(), gb.getWidth(), gb.getHeight(), 3,
                    gb.isHovered() ? 0xFF3A3A44 : 0xFF2C2C34);
            context.drawCenteredTextWithShadow(this.textRenderer, "⚙", gb.getX() + gb.getWidth() / 2, gb.getY() + 3, 0xFFCBD5E1);
        }
    }

    private static void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            int dx = 0;
            if (dy < r) {
                int cy = r - dy;
                dx = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - cy * cy)));
            } else if (dy >= h - r) {
                int cy = dy - (h - r - 1);
                dx = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - cy * cy)));
            }
            ctx.fill(x + dx, y + dy, x + w - dx, y + dy + 1, color);
        }
    }

    @Override
    public void close() {
        ProfileManager.saveProfile(ProfileManager.activeProfile);
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
