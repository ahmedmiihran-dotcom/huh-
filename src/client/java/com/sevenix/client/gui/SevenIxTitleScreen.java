package com.sevenix.client.gui;

import com.sevenix.client.SevenIxClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SevenIxTitleScreen extends Screen {
    private static final Identifier BG_TEXTURE = Identifier.of(SevenIxClient.MOD_ID, "textures/gui/title_bg.png");

    private record MenuEntry(ButtonWidget widget, String label) {}
    private static class Ember {
        float x, y, speedY, speedX, size;
        int alpha;
    }

    private final List<MenuEntry> menuEntries = new ArrayList<>();
    private final List<Ember> embers = new ArrayList<>();
    private final Random rng = new Random(777L);

    public SevenIxTitleScreen() {
        super(Text.literal("7ix PvP Client"));
    }

    @Override
    protected void init() {
        menuEntries.clear();
        int panelW = 210;
        int menuX = 24;
        int startY = this.height / 2 - 48;
        int btnW = panelW - 48;
        int btnH = 24;
        int gap = 30;

        addGothicButton(menuX, startY, btnW, btnH, "Singleplayer", () ->
                this.client.setScreen(new SelectWorldScreen(this)));
        addGothicButton(menuX, startY + gap, btnW, btnH, "Multiplayer", () ->
                this.client.setScreen(new MultiplayerScreen(this)));
        addGothicButton(menuX, startY + gap * 2, btnW, btnH, "7ix Settings", () ->
                this.client.setScreen(new ClickGuiScreen(this)));
        addGothicButton(menuX, startY + gap * 3, btnW, btnH, "Options", () ->
                this.client.setScreen(new OptionsScreen(this, this.client.options)));
        addGothicButton(menuX, startY + gap * 4, btnW, btnH, "Quit Game", () ->
                this.client.scheduleStop());

        if (embers.isEmpty()) {
            for (int i = 0; i < 42; i++) {
                Ember e = new Ember();
                e.x = rng.nextFloat();
                e.y = rng.nextFloat();
                e.speedY = 0.0006f + rng.nextFloat() * 0.0014f;
                e.speedX = (rng.nextFloat() - 0.5f) * 0.0004f;
                e.size = 1.0f + rng.nextFloat() * 2.0f;
                e.alpha = 90 + rng.nextInt(140);
                embers.add(e);
            }
        }
    }

    private void addGothicButton(int x, int y, int w, int h, String label, Runnable action) {
        ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> action.run())
                .dimensions(x, y, w, h)
                .build();
        btn.setAlpha(0.0f);
        this.addDrawableChild(btn);
        menuEntries.add(new MenuEntry(btn, label));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Blood-Moon Spruce Valley background
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BG_TEXTURE, 0, 0, 0f, 0f, this.width, this.height, this.width, this.height);

        // 2. Live 60 FPS pulsing blood-moon mist & rising embers
        long now = System.currentTimeMillis();
        int pulseAlpha = (int) (18 + 14 * Math.sin(now / 900.0));
        context.fill(0, 0, this.width, this.height, (pulseAlpha << 24) | 0x55080A);

        for (Ember e : embers) {
            e.y -= e.speedY;
            e.x += e.speedX;
            if (e.y < 0f) {
                e.y = 1.02f;
                e.x = rng.nextFloat();
            }
            int ex = (int) (e.x * this.width);
            int ey = (int) (e.y * this.height);
            int s = (int) Math.ceil(e.size);
            int color = (e.alpha << 24) | 0xEF4444;
            context.fill(ex, ey, ex + s, ey + s, color);
        }

        // 3. Sleek dark translucent left sidebar (Style 3)
        int panelW = 210;
        context.fill(0, 0, panelW, this.height, 0xC80B080A);
        context.fill(panelW, 0, panelW + 1, this.height, 0x70DC2626);

        // Title & thin crimson divider
        int titleY = this.height / 2 - 96;
        context.drawCenteredTextWithShadow(this.textRenderer, "7ix PvP Client", panelW / 2, titleY, 0xFFF87171);
        context.drawCenteredTextWithShadow(this.textRenderer, "Minecraft 1.21.11", panelW / 2, titleY + 12, 0xFF94A3B8);
        context.fill(24, titleY + 28, panelW - 24, titleY + 29, 0x90DC2626);

        super.render(context, mouseX, mouseY, delta);

        // 4. Flat dark-crimson Style 3 buttons
        for (MenuEntry entry : menuEntries) {
            ButtonWidget b = entry.widget();
            int bx = b.getX();
            int by = b.getY();
            int bw = b.getWidth();
            int bh = b.getHeight();
            boolean hovered = b.isHovered();

            int fill = hovered ? 0xCC3B1014 : 0x991C0D10;
            int border = hovered ? 0xFFEF4444 : 0xFF6B1D24;

            context.fill(bx, by, bx + bw, by + bh, fill);
            context.fill(bx, by, bx + bw, by + 1, border);
            context.fill(bx, by + bh - 1, bx + bw, by + bh, border);
            context.fill(bx, by, bx + 1, by + bh, border);
            context.fill(bx + bw - 1, by, bx + bw, by + bh, border);

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    entry.label(),
                    bx + bw / 2,
                    by + (bh - 8) / 2,
                    hovered ? 0xFFFFFFFF : 0xFFE2E8F0
            );
        }

        // Bottom footer
        context.drawTextWithShadow(this.textRenderer, "7ix Client • 1.21.11", 12, this.height - 14, 0xFF64748B);
    }
}
