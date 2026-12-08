package com.sevenix.client.gui;

import com.sevenix.client.SevenIxClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SevenIxTitleScreen extends Screen {
    private static final Identifier BG_TEXTURE = Identifier.of(SevenIxClient.MOD_ID, "textures/gui/title_bg.png");

    public SevenIxTitleScreen() {
        super(Text.literal("7ix Client"));
    }

    @Override
    protected void init() {
        int menuX = 48;
        int startY = this.height / 2 - 48;
        int btnW = 175;
        int btnH = 22;
        int gap = 28;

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
    }

    private void addGothicButton(int x, int y, int w, int h, String label, Runnable action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, h)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Fullscreen blood-moon castle background artwork
        context.drawTexture(RenderLayer::getGuiTextured, BG_TEXTURE, 0, 0, 0f, 0f, this.width, this.height, this.width, this.height);

        // Subtle left-side gothic menu panel vignette & divider lines
        int panelX = 40;
        int startY = this.height / 2 - 58;
        context.fill(panelX, startY, panelX + 190, startY + 158, 0x7008080C);
        context.fill(panelX, startY, panelX + 2, startY + 158, 0xFFB91C1C);

        // 7ix Client watermark header
        context.drawTextWithShadow(this.textRenderer, "7ix Client", panelX + 8, startY - 18, 0xFFDC2626);
        context.drawTextWithShadow(this.textRenderer, "Minecraft 1.21.11", panelX + 8, this.height - 16, 0xFF94A3B8);

        super.render(context, mouseX, mouseY, delta);
    }
}
