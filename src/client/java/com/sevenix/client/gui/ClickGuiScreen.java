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

    private int winX, winY, winW, winH;
    private static final int SIDEBAR_W = 148;
    private static final int HEADER_H = 34;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("7ix PvP Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        dynamicWidgets.clear();
        styledButtons.clear();
        groupHeaders.clear();

        winW = Math.min(this.width - 28, 580);
        winH = Math.min(this.height - 24, 340);
        winX = (this.width - winW) / 2;
        winY = (this.height - winH) / 2;

        // Search bar in sidebar
        searchField = new TextFieldWidget(this.textRenderer, winX + 10, winY + HEADER_H + 8, SIDEBAR_W - 20, 18, Text.literal("Search..."));
        searchField.setPlaceholder(Text.literal("Search modules..."));
        searchField.setChangedListener(s -> {
            scrollOffset = 0;
            rebuildModuleCards();
        });
        this.addDrawableChild(searchField);

        // Top-right header buttons: Edit HUD, Profile, Theme
        addHeaderButton(winX + winW - 252, winY + 8, 66, 18, "Edit HUD", () -> {
            if (this.client != null) this.client.setScreen(new HudEditorScreen(this));
        });
        addHeaderButton(winX + winW - 180, winY + 8, 78, 18, "Prof: " + ProfileManager.activeProfile, () -> {
            String next = ProfileManager.activeProfile.equals("default") ? "ranked" : "default";
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            ProfileManager.loadProfile(next);
            this.init();
        });
        addHeaderButton(winX + winW - 96, winY + 8, 86, 18, ProfileManager.activeTheme, () -> {
            ProfileManager.activeTheme = switch (ProfileManager.activeTheme) {
                case "Crimson Eclipse" -> "Midnight Cyan";
                case "Midnight Cyan" -> "Obsidian Gold";
                default -> "Crimson Eclipse";
            };
            ProfileManager.saveProfile(ProfileManager.activeProfile);
            this.init();
        });

        // Category tabs
        int catY = winY + HEADER_H + 34;
        for (Category cat : Category.values()) {
            ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> {
                selectedCategory = cat;
                scrollOffset = 0;
                if (searchField != null) searchField.setText("");
                this.init();
            }).dimensions(winX + 10, catY, SIDEBAR_W - 20, 22).build();
            btn.setAlpha(0.0f);
            this.addDrawableChild(btn);
            styledButtons.add(new StyledButton(btn, cat.getDisplayName(), null, true, cat));
            catY += 26;
        }

        // Scroll buttons at bottom of sidebar
        addHeaderButton(winX + 10, winY + winH - 26, 60, 18, "▲ Up", () -> {
            if (scrollOffset > 0) {
                scrollOffset--;
                rebuildModuleCards();
            }
        });
        addHeaderButton(winX + 78, winY + winH - 26, 60, 18, "▼ Down", () -> {
            scrollOffset++;
            rebuildModuleCards();
        });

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

        Map<String, List<SevenIxModule>> groups = new LinkedHashMap<>();
        for (SevenIxModule mod : sourceList) {
            String grp = query.isEmpty() ? getSubGroup(mod) : mod.getCategory().getDisplayName();
            groups.computeIfAbsent(grp, k -> new ArrayList<>()).add(mod);
        }

        int areaX = winX + SIDEBAR_W + 12;
        int areaW = winW - SIDEBAR_W - 24;
        int colW = (areaW - 8) / 2;
        int topBound = winY + HEADER_H + 26;
        int botBound = winY + winH - 12;
        int curY = topBound - scrollOffset * 38;

        for (Map.Entry<String, List<SevenIxModule>> entry : groups.entrySet()) {
            if (curY >= topBound - 4 && curY <= botBound - 16) {
                groupHeaders.add(new GroupHeader(entry.getKey(), curY));
            }
            curY += 15;

            List<SevenIxModule> mods = entry.getValue();
            for (int i = 0; i < mods.size(); i += 2) {
                if (curY >= topBound && curY + 34 <= botBound) {
                    addModuleCard(mods.get(i), areaX, curY, colW);
                    if (i + 1 < mods.size()) {
                        addModuleCard(mods.get(i + 1), areaX + colW + 8, curY, colW);
                    }
                }
                curY += 38;
            }
            curY += 6;
        }
    }

    private void addModuleCard(SevenIxModule mod, int x, int y, int w) {
        ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> {
            mod.toggle();
            ProfileManager.saveProfile(ProfileManager.activeProfile);
        }).dimensions(x, y, w, 34).build();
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

        // 1. Dimmed world + crimson storm aura behind floating window
        context.fill(0, 0, this.width, this.height, 0xB8060407);
        drawLightningStrikes(context, accent);

        // 2. Centered Crimson Storm Floating Window (Concept 1)
        context.fill(winX - 2, winY - 2, winX + winW + 2, winY + winH + 2, (accent & 0x00FFFFFF) | 0x45000000);
        drawBorderedBox(context, winX, winY, winW, winH, 0xEC0D0A0E, accent);

        // Sidebar & Header panels
        context.fill(winX + 1, winY + HEADER_H, winX + SIDEBAR_W, winY + winH - 1, 0xD8110C10);
        context.fill(winX + SIDEBAR_W, winY + HEADER_H, winX + SIDEBAR_W + 1, winY + winH - 1, 0x55EF4444);
        context.fill(winX + 1, winY + 1, winX + winW - 1, winY + HEADER_H, 0xF0150D12);
        context.fill(winX + 1, winY + HEADER_H, winX + winW - 1, winY + HEADER_H + 1, accent);

        // Branding: "7ix PvP Client" + version pill
        context.drawTextWithShadow(this.textRenderer, "7ix PvP Client", winX + 12, winY + 13, accent);
        int badgeX = winX + 18 + this.textRenderer.getWidth("7ix PvP Client");
        context.fill(badgeX, winY + 11, badgeX + 36, winY + 23, 0xFF271418);
        context.drawCenteredTextWithShadow(this.textRenderer, "1.21.11", badgeX + 18, winY + 13, 0xFFCBD5E1);

        // Category title inside content area
        String catHeader = selectedCategory.getDisplayName().toUpperCase(Locale.ROOT) + " MODULES";
        int hdrX = winX + SIDEBAR_W + 12;
        int hdrY = winY + HEADER_H + 9;
        context.drawTextWithShadow(this.textRenderer, catHeader, hdrX, hdrY, 0xFFFFFFFF);
        int lineStart = hdrX + this.textRenderer.getWidth(catHeader) + 8;
        if (lineStart < winX + winW - 12) {
            context.fill(lineStart, hdrY + 4, winX + winW - 12, hdrY + 5, 0x80EF4444);
        }

        super.render(context, mouseX, mouseY, delta);

        // Sub-group headers
        for (GroupHeader gh : groupHeaders) {
            context.drawTextWithShadow(this.textRenderer, "▸ " + gh.title(), hdrX, gh.y(), accent);
        }

        // Render sleek Concept 1 cards & glowing toggle switches
        for (StyledButton sb : styledButtons) {
            ButtonWidget b = sb.widget();
            int bx = b.getX();
            int by = b.getY();
            int bw = b.getWidth();
            int bh = b.getHeight();
            boolean hovered = b.isHovered();

            if (sb.module() != null) {
                SevenIxModule mod = sb.module();
                boolean on = mod.isEnabled();
                int fill = hovered ? 0xDD221216 : (on ? 0xCC181014 : 0xAA120E12);
                int border = hovered ? accent : (on ? ((accent & 0x00FFFFFF) | 0x99000000) : 0xFF2D1F24);
                drawBorderedBox(context, bx, by, bw, bh, fill, border);

                context.drawTextWithShadow(this.textRenderer, mod.getName(), bx + 8, by + 6, on ? 0xFFFFFFFF : 0xFFCBD5E1);

                String desc = mod.getDescription();
                int maxDescW = bw - 16;
                while (this.textRenderer.getWidth(desc) > maxDescW && desc.length() > 4) {
                    desc = desc.substring(0, desc.length() - 4) + "...";
                }
                context.drawTextWithShadow(this.textRenderer, desc, bx + 8, by + 19, 0xFF94A3B8);

                // Glowing ON/OFF toggle switch on top-right
                int swW = 24, swH = 11;
                int sx = bx + bw - swW - 8;
                int sy = by + 5;
                context.fill(sx, sy, sx + swW, sy + swH, on ? accent : 0xFF3F3F46);
                int knobX = on ? sx + swW - 10 : sx + 2;
                context.fill(knobX, sy + 2, knobX + 8, sy + swH - 2, 0xFFFFFFFF);
            } else if (sb.isCategory()) {
                boolean active = sb.cat() == selectedCategory;
                int fill = active ? 0xCC3A1116 : (hovered ? 0xAA240F14 : 0x60140D11);
                int border = active ? accent : (hovered ? 0xFF7F1D1D : 0xFF2D1A1F);
                drawBorderedBox(context, bx, by, bw, bh, fill, border);
                if (active) {
                    context.fill(bx, by, bx + 2, by + bh, accent);
                }
                context.drawTextWithShadow(this.textRenderer, sb.label(), bx + 8, by + 7, active ? 0xFFFFFFFF : 0xFFCBD5E1);
            } else {
                int fill = hovered ? 0xCC3B1014 : 0xAA1C1014;
                int border = hovered ? accent : 0xFF6B1D24;
                drawBorderedBox(context, bx, by, bw, bh, fill, border);
                context.drawCenteredTextWithShadow(this.textRenderer, sb.label(), bx + bw / 2, by + 5, 0xFFE2E8F0);
            }
        }
    }

    private void drawLightningStrikes(DrawContext ctx, int accent) {
        long tick = System.currentTimeMillis() / 160L;
        Random rng = new Random(tick * 31L + 7L);
        int rgb = accent & 0x00FFFFFF;

        // 3 animated jagged red lightning bolts crackling around the floating window
        for (int b = 0; b < 3; b++) {
            int x = (b == 0) ? (winX + 40 + rng.nextInt(Math.max(20, winW / 2)))
                    : (b == 1) ? (winX - 18 + rng.nextInt(30))
                    : (winX + winW - 20 + rng.nextInt(30));
            int y = (b == 0) ? Math.max(0, winY - 26) : (winY + 20 + rng.nextInt(80));

            for (int seg = 0; seg < 10; seg++) {
                int nx = x + (rng.nextInt(29) - 14);
                int ny = y + 10 + rng.nextInt(14);
                drawBoltSegment(ctx, x, y, nx, ny, 0x60000000 | rgb, 4);
                drawBoltSegment(ctx, x, y, nx, ny, 0xE0000000 | rgb, 2);
                drawBoltSegment(ctx, x, y, nx, ny, 0xFFFFFFFF, 1);
                x = nx;
                y = ny;
            }
        }
    }

    private static void drawBoltSegment(DrawContext ctx, int x1, int y1, int x2, int y2, int color, int thickness) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i += 2) {
            float t = i / (float) steps;
            int px = Math.round(x1 + (x2 - x1) * t);
            int py = Math.round(y1 + (y2 - y1) * t);
            ctx.fill(px - thickness / 2, py - thickness / 2, px + (thickness + 1) / 2, py + (thickness + 1) / 2, color);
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
