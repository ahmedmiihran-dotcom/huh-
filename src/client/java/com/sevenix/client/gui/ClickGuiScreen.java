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

import java.util.List;

public class ClickGuiScreen extends Screen {
    private final Screen parent;
    private Category selectedCategory = Category.PVP_COMBAT;
    private TextFieldWidget searchField;
    private int scrollOffset = 0;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("7ix Client — ClickGUI"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        int accent = ProfileManager.getAccentColor();

        // Module Search bar
        searchField = new TextFieldWidget(this.textRenderer, 20, 34, 180, 18, Text.literal("Search modules..."));
        searchField.setPlaceholder(Text.literal("Search 95+ modules..."));
        searchField.setChangedListener(s -> {
            scrollOffset = 0;
            rebuildModuleButtons();
        });
        this.addDrawableChild(searchField);

        // Theme & Profile quick buttons
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Theme: " + ProfileManager.activeTheme), b -> {
            ProfileManager.activeTheme = switch (ProfileManager.activeTheme) {
                case "Crimson Eclipse" -> "Midnight Cyan";
                case "Midnight Cyan" -> "Obsidian Gold";
                default -> "Crimson Eclipse";
            };
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        }).dimensions(this.width - 175, 10, 155, 18).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Profile: " + ProfileManager.activeProfile), b -> {
            String next = ProfileManager.activeProfile.equals("default") ? "ranked" : "default";
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            ProfileManager.loadProfile(next);
            this.init();
        }).dimensions(this.width - 300, 10, 115, 18).build());

        // Category tabs on left
        int catY = 62;
        for (Category cat : Category.values()) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(cat.getDisplayName()), b -> {
                selectedCategory = cat;
                scrollOffset = 0;
                if (searchField != null) searchField.setText("");
                this.init();
            }).dimensions(20, catY, 180, 20).build());
            catY += 24;
        }

        rebuildModuleButtons();
    }

    private void rebuildModuleButtons() {
        String query = searchField != null ? searchField.getText() : "";
        List<SevenIxModule> list = query.isEmpty()
                ? ModuleManager.getByCategory(selectedCategory)
                : ModuleManager.search(query);

        // Remove old module toggle buttons (keep search + category + top buttons)
        this.children().removeIf(el -> el instanceof ModuleButton);
        this.drawables.removeIf(el -> el instanceof ModuleButton);

        int startX = 218;
        int startY = 34;
        int colW = Math.max(150, (this.width - 240) / 2);
        int maxRows = Math.max(1, (this.height - 60) / 24);

        int idx = 0;
        for (int i = scrollOffset; i < list.size() && idx < maxRows * 2; i++, idx++) {
            SevenIxModule mod = list.get(i);
            int col = idx % 2;
            int row = idx / 2;
            int bx = startX + col * (colW + 8);
            int by = startY + row * 24;
            this.addDrawableChild(new ModuleButton(bx, by, colW, 20, mod));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) scrollOffset += 2;
        else if (verticalAmount > 0 && scrollOffset >= 2) scrollOffset -= 2;
        rebuildModuleButtons();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xC80B0C10);
        int accent = ProfileManager.getAccentColor();
        context.fill(0, 0, this.width, 28, 0xE014161D);
        context.fill(0, 28, this.width, 30, accent);
        context.drawTextWithShadow(this.textRenderer, "7ix Client — " + selectedCategory.getDisplayName(), 20, 10, accent);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ProfileManager.saveProfile(ProfileManager.activeProfile);
        if (this.client != null) this.client.setScreen(this.parent);
    }

    private static class ModuleButton extends ButtonWidget {
        private final SevenIxModule module;

        public ModuleButton(int x, int y, int width, int height, SevenIxModule module) {
            super(x, y, width, height, formatText(module), btn -> {
                module.toggle();
                btn.setMessage(formatText(module));
                ProfileManager.saveProfile(ProfileManager.activeProfile);
            }, DEFAULT_NARRATION_SUPPLIER);
            this.module = module;
        }

        private static Text formatText(SevenIxModule m) {
            return Text.literal((m.isEnabled() ? "§a[ON] §f" : "§7[OFF] §7") + m.getName());
        }
    }
}
