package com.sevenix.client.gui;

import com.sevenix.client.SevenIxClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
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
    public static boolean bypassVanillaOnce = false;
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
        super(Text.literal("7IX CLIENT"));
    }

    @Override
    protected void init() {
        menuEntries.clear();
        int btnW = 186;
        int btnH = 22;
        int gap = 26;
        int menuX = (this.width - btnW) / 2;
        int startY = this.height / 2 - 28;

        addPillButton(menuX, startY, btnW, btnH, "Singleplayer", () ->
                this.client.setScreen(new SelectWorldScreen(this)));
        addPillButton(menuX, startY + gap, btnW, btnH, "Multiplayer", () ->
                this.client.setScreen(new MultiplayerScreen(this)));
        addPillButton(menuX, startY + gap * 2, btnW, btnH, "Client", () ->
                this.client.setScreen(new ClickGuiScreen(this)));
        addPillButton(menuX, startY + gap * 3, btnW, btnH, "Options", () ->
                this.client.setScreen(new OptionsScreen(this, this.client.options)));
        addPillButton(menuX, startY + gap * 4 + 10, btnW, btnH, "Quit", () ->
                this.client.scheduleStop());

        // Top-right Vanilla Menu pill button
        addPillButton(this.width - 118, 44, 104, 15, "Vanilla Menu", () -> {
            SevenIxTitleScreen.bypassVanillaOnce = true;
            this.client.setScreen(new TitleScreen());
        });

        if (embers.isEmpty()) {
            for (int i = 0; i < 55; i++) {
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

    private void addPillButton(int x, int y, int w, int h, String label, Runnable action) {
        ButtonWidget btn = ButtonWidget.builder(Text.empty(), b -> action.run())
                .dimensions(x, y, w, h)
                .build();
        btn.setAlpha(0.0f);
        this.addDrawableChild(btn);
        menuEntries.add(new MenuEntry(btn, label));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Style 3 Blood-Moon Spruce Valley background
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BG_TEXTURE, 0, 0, 0f, 0f, this.width, this.height, this.width, this.height);

        // 2. Live pulsing blood-moon mist & rising embers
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
            context.fill(ex, ey, ex + s, ey + s, (e.alpha << 24) | 0xEF4444);
        }

        // 3. Center header: 7IX CLIENT + red divider + MINECRAFT 1.21.11
        int titleY = this.height / 2 - 84;
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(2.0f, 2.0f);
        context.drawCenteredTextWithShadow(this.textRenderer, "7IX CLIENT", this.width / 4, titleY / 2, 0xFFFFFFFF);
        context.getMatrices().popMatrix();

        context.fill(this.width / 2 - 92, titleY + 24, this.width / 2 + 92, titleY + 26, 0xFFDC2626);
        context.drawCenteredTextWithShadow(this.textRenderer, "M I N E C R A F T  1 . 2 1 . 1 1", this.width / 2, titleY + 34, 0xFF94A3B8);

        // 4. Top-right Profile Pill (7ix / Ready)
        int profX = this.width - 118;
        int profY = 12;
        int profW = 104;
        int profH = 26;
        drawPillButton(context, profX, profY, profW, profH, 0xCC1E090C, 0xFF6B1D24);
        context.fill(profX + 10, profY + 5, profX + 26, profY + 21, 0xFF0A0A0C);
        context.fill(profX + 12, profY + 14, profX + 24, profY + 19, 0xFF991B1B);
        String username = (this.client != null && this.client.getSession() != null)
                ? this.client.getSession().getUsername() : "7ix";
        context.drawTextWithShadow(this.textRenderer, username, profX + 32, profY + 5, 0xFFE2E8F0);
        context.drawTextWithShadow(this.textRenderer, "Ready", profX + 32, profY + 14, 0xFF94A3B8);

        super.render(context, mouseX, mouseY, delta);

        // 5. Sleek dark black-blood pill buttons
        for (MenuEntry entry : menuEntries) {
            ButtonWidget b = entry.widget();
            int bx = b.getX();
            int by = b.getY();
            int bw = b.getWidth();
            int bh = b.getHeight();
            boolean hovered = b.isHovered();

            int fill = hovered ? 0xE63D0A10 : 0xD81B181E;
            int border = hovered ? 0xFFEF4444 : 0xFF3A1D24;
            drawPillButton(context, bx, by, bw, bh, fill, border);

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    entry.label(),
                    bx + bw / 2,
                    by + (bh - 8) / 2,
                    hovered ? 0xFFFFFFFF : 0xFFE2E8F0
            );
        }

        // Bottom-left version
        context.drawTextWithShadow(this.textRenderer, "7ix Client 1.0.0", 8, this.height - 14, 0xFF94A3B8);
    }

    private static void drawPillButton(DrawContext ctx, int x, int y, int w, int h, int fill, int border) {
        int r = h / 2;
        for (int dy = 0; dy < h; dy++) {
            int cy = dy - r;
            int dx = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - cy * cy)));
            int lx = x + dx;
            int rx = x + w - dx;
            if (dy == 0 || dy == h - 1) {
                ctx.fill(lx, y + dy, rx, y + dy + 1, border);
            } else {
                ctx.fill(lx, y + dy, lx + 1, y + dy + 1, border);
                ctx.fill(rx - 1, y + dy, rx, y + dy + 1, border);
                ctx.fill(lx + 1, y + dy, rx - 1, y + dy + 1, fill);
            }
        }
    }
}
