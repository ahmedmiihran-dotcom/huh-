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
    private Category selectedCategory = Category.PVP_COMBAT;
    private TextFieldWidget searchField;

    private record StyledButton(ButtonWidget widget, String label, SevenIxModule module, boolean isCategory, Category cat) {}
    private record GroupHeader(String title, int y) {}

    private final List<ButtonWidget> dynamicWidgets = new ArrayList<>();
    private final List<StyledButton> styledButtons = new ArrayList<>();
    private final List<GroupHeader> groupHeaders = new ArrayList<>();
    private int scrollOffset = 0;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("7ix Client — Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        dynamicWidgets.clear();
        styledButtons.clear();
        groupHeaders.clear();

        // Search bar
        searchField = new TextFieldWidget(this.textRenderer, 16, 40, 176, 18, Text.literal("Search..."));
        searchField.setPlaceholder(Text.literal("Search modules..."));
        searchField.setChangedListener(s -> {
            scrollOffset = 0;
            rebuildModuleCards();
        });
        this.addDrawableChild(searchField);

        // Top-right Profile & Theme styled buttons
        addHeaderButton(this.width - 292, 9, 118, 18, "Profile: " + ProfileManager.activeProfile, () -> {
            String next = ProfileManager.activeProfile.equals("default") ? "ranked" : "default";
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            ProfileManager.loadProfile(next);
            this.init();
        });

        addHeaderButton(this.width - 166, 9, 150, 18, "Theme: " + ProfileManager.activeTheme, () -> {
            ProfileManager.activeTheme = switch (ProfileManager.activeTheme) {
                case "Crimson Eclipse" -> "Midnight Cyan";
                case "Midnight Cyan" -> "Obsidian Gold";
                default -> "Crimson Eclipse";
            };
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        });

        // Left Category Sidebar
        int catY = 68;
        for (Category cat : Category.values()) {
            ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> {
                selectedCategory = cat;
                scrollOffset = 0;
                if (searchField != null) searchField.setText("");
                this.init();
            }).dimensions(16, catY, 176, 22).build();
            btn.setAlpha(0.0f);
            this.addDrawableChild(btn);
            styledButtons.add(new StyledButton(btn, cat.getDisplayName(), null, true, cat));
            catY += 26;
        }

        rebuildModuleCards();
    }

    private void addHeaderButton(int x, int y, int w, int h, String label, Runnable action) {
        ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> action.run()).dimensions(x, y, w, h).build();
        btn.setAlpha(0.0f);
        this.addDrawableChild(btn);
        styledButtons.add(new StyledButton(btn, label, null, false, null));
    }

    private void rebuildModuleCards() {
        for (ButtonWidget w : dynamicWidgets) {
            this.remove(w);
        }
        dynamicWidgets.clear();
        styledButtons.removeIf(sb -> sb.module() != null);
        groupHeaders.clear();

        String query = searchField != null ? searchField.getText().trim() : "";
        List<SevenIxModule> sourceList = query.isEmpty()
                ? ModuleManager.getByCategory(selectedCategory)
                : ModuleManager.search(query);

        // Organize into sub-groups
        Map<String, List<SevenIxModule>> groups = new LinkedHashMap<>();
        for (SevenIxModule mod : sourceList) {
            String grp = query.isEmpty() ? getSubGroup(mod) : mod.getCategory().getDisplayName();
            groups.computeIfAbsent(grp, k -> new ArrayList<>()).add(mod);
        }

        int startX = 212;
        int colW = Math.max(150, (this.width - 232) / 2);
        int curY = 42 - scrollOffset * 26;

        for (Map.Entry<String, List<SevenIxModule>> entry : groups.entrySet()) {
            if (curY >= 34 && curY <= this.height - 24) {
                groupHeaders.add(new GroupHeader(entry.getKey(), curY));
            }
            curY += 16;

            List<SevenIxModule> mods = entry.getValue();
            for (int i = 0; i < mods.size(); i += 2) {
                if (curY >= 36 && curY <= this.height - 26) {
                    addModuleCard(mods.get(i), startX, curY, colW);
                    if (i + 1 < mods.size()) {
                        addModuleCard(mods.get(i + 1), startX + colW + 8, curY, colW);
                    }
                }
                curY += 26;
            }
            curY += 6;
        }
    }

    private void addModuleCard(SevenIxModule mod, int x, int y, int w) {
        ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> {
            mod.toggle();
            ProfileManager.saveProfile(ProfileManager.activeProfile);
        }).dimensions(x, y, w, 22).build();
        btn.setAlpha(0.0f);
        this.addDrawableChild(btn);
        dynamicWidgets.add(btn);
        styledButtons.add(new StyledButton(btn, mod.getName(), mod, false, null));
    }

    private static String getSubGroup(SevenIxModule mod) {
        String id = mod.getId();
        return switch (mod.getCategory()) {
            case PVP_COMBAT -> {
                if (id.contains("cps") || id.contains("hit_counter") || id.contains("combo") || id.contains("kill_counter") || id.contains("totem_pop") || id.contains("timer") || id.contains("reach"))
                    yield "Counters & Timers";
                if (id.contains("target") || id.contains("armor_durability") || id.contains("damage_indicator") || id.contains("bow_charge") || id.contains("critical"))
                    yield "Target & Combat HUD";
                yield "Effects & Customizers";
            }
            case MOVEMENT_CAMERA -> {
                if (id.contains("sprint") || id.contains("sneak") || id.contains("speed") || id.contains("jump"))
                    yield "Movement & Indicators";
                yield "Camera & FOV";
            }
            case HUD_INFO -> {
                if (id.contains("fps") || id.contains("ping") || id.contains("coord") || id.contains("direction") || id.contains("biome") || id.contains("clock") || id.contains("memory") || id.contains("server"))
                    yield "System & World Info";
                yield "Combat & Status Overlays";
            }
            case INVENTORY_EQUIPMENT -> {
                if (id.contains("counter") || id.contains("offhand"))
                    yield "Item Counters";
                yield "Inventory Utilities & Previews";
            }
            case WORLD_VISUALS -> {
                if (id.contains("map") || id.contains("waypoint") || id.contains("death"))
                    yield "Navigation & Waypoints";
                if (id.contains("no_") || id.contains("fullbright"))
                    yield "Visibility & Clean Screen";
                yield "Atmosphere & Particles";
            }
            case PLAYER_ENEMY -> {
                if (id.contains("nametag") || id.contains("distance") || id.contains("friend") || id.contains("enemy") || id.contains("team"))
                    yield "Nametags & Relations";
                yield "Radar & Equipment";
            }
            case CUSTOMIZATION_PERF -> {
                if (id.contains("optimizer"))
                    yield "Performance Boost";
                yield "UI, Themes & Profiles";
            }
        };
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) scrollOffset += 1;
        else if (verticalAmount > 0 && scrollOffset > 0) scrollOffset -= 1;
        rebuildModuleCards();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int accent = ProfileManager.getAccentColor();
        int accentDim = (accent & 0x00FFFFFF) | 0x55000000;

        // Blood-Moon Style 3 dark obsidian-crimson backdrop
        context.fill(0, 0, this.width, this.height, 0xD809070A);
        // Left sidebar panel
        context.fill(0, 34, 200, this.height, 0xC80E090C);
        context.fill(200, 34, 201, this.height, accentDim);

        // Top header bar
        context.fill(0, 0, this.width, 34, 0xEB120A0D);
        context.fill(0, 33, this.width, 35, accent);
        context.drawTextWithShadow(this.textRenderer, "7ix Client  •  " + selectedCategory.getDisplayName(), 16, 13, accent);

        super.render(context, mouseX, mouseY, delta);

        // Sub-group section headers
        for (GroupHeader gh : groupHeaders) {
            context.drawTextWithShadow(this.textRenderer, "▸ " + gh.title(), 212, gh.y(), accent);
            int lineX = 218 + this.textRenderer.getWidth("▸ " + gh.title());
            if (lineX < this.width - 20) {
                context.fill(lineX, gh.y() + 4, this.width - 16, gh.y() + 5, 0x35FFFFFF);
            }
        }

        // Render sleek Style 3 buttons & module cards
        for (StyledButton sb : styledButtons) {
            ButtonWidget b = sb.widget();
            int bx = b.getX();
            int by = b.getY();
            int bw = b.getWidth();
            int bh = b.getHeight();
            boolean hovered = b.isHovered();

            if (sb.module() != null) {
                boolean on = sb.module().isEnabled();
                int fill = hovered ? 0xCC2C1015 : (on ? 0xAA1C0C10 : 0x88110C0F);
                int border = hovered ? accent : (on ? ((accent & 0x00FFFFFF) | 0xAA000000) : 0xFF3A1D22);
                drawBorderedBox(context, bx, by, bw, bh, fill, border);

                context.drawTextWithShadow(this.textRenderer, sb.label(), bx + 8, by + 7, on ? 0xFFFFFFFF : 0xFF94A3B8);

                // Sleek ON/OFF pill on right
                String pill = on ? "ON" : "OFF";
                int pillW = 28;
                int px = bx + bw - pillW - 6;
                int py = by + 4;
                context.fill(px, py, px + pillW, py + 14, on ? accent : 0xFF27272A);
                context.drawCenteredTextWithShadow(this.textRenderer, pill, px + pillW / 2, py + 3, 0xFFFFFFFF);
            } else if (sb.isCategory()) {
                boolean active = sb.cat() == selectedCategory;
                int fill = active ? 0xCC3B1014 : (hovered ? 0xAA240E12 : 0x70140B0E);
                int border = active ? accent : (hovered ? 0xFF991B1B : 0xFF3F1D22);
                drawBorderedBox(context, bx, by, bw, bh, fill, border);
                if (active) {
                    context.fill(bx, by, bx + 2, by + bh, accent);
                }
                context.drawTextWithShadow(this.textRenderer, sb.label(), bx + 10, by + 7, active ? 0xFFFFFFFF : 0xFFCBD5E1);
            } else {
                int fill = hovered ? 0xCC3B1014 : 0x991C0D10;
                int border = hovered ? accent : 0xFF6B1D24;
                drawBorderedBox(context, bx, by, bw, bh, fill, border);
                context.drawCenteredTextWithShadow(this.textRenderer, sb.label(), bx + bw / 2, by + 5, 0xFFE2E8F0);
            }
        }
    }

    private static void drawBorderedBox(DrawContext ctx, int x, int y, int w, int h, int fill, int border) {
        ctx.fill(x, y, x + w, y + h, fill);
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + h - 1, x + w, y + h, border);
        ctx.fill(x, y, x + 1, y + h, border);
        ctx.fill(x + w - 1, y, x + w, y + h, border);
    }

    @Override
    public void close() {
        ProfileManager.saveProfile(ProfileManager.activeProfile);
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
