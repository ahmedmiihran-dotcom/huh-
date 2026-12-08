package com.sevenix.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private ResourceReload reload;

    @Unique private float sevenix$smoothProgress = 0.0f;
    @Unique private long sevenix$startMs = -1L;
    @Unique private long sevenix$completeMs = -1L;

    @Inject(method = "render", at = @At("TAIL"))
    private void sevenix$renderCustomLoading(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        if (this.client == null) return;

        long now = System.currentTimeMillis();
        if (this.sevenix$startMs == -1L) {
            this.sevenix$startMs = now;
        }

        float target = this.reload.getProgress();
        this.sevenix$smoothProgress += (target - this.sevenix$smoothProgress) * 0.2f;

        if (this.reload.isComplete() && this.sevenix$completeMs == -1L) {
            this.sevenix$completeMs = now;
        }

        float alphaFactor = 1.0f;
        if (this.sevenix$completeMs != -1L) {
            long elapsed = now - this.sevenix$completeMs;
            alphaFactor = Math.max(0.0f, 1.0f - (elapsed / 450.0f));
        }
        if (alphaFactor <= 0.01f) return;

        int sw = context.getScaledWindowWidth();
        int sh = context.getScaledWindowHeight();
        int bgAlpha = (int) (255 * alphaFactor);
        int fgAlpha = (int) (255 * alphaFactor);

        // Full pure black screen
        context.fill(0, 0, sw, sh, (bgAlpha << 24) | 0x000000);

        // Smooth pop-up scale animation for "7IX CLIENT"
        float popT = Math.min(1.0f, (now - this.sevenix$startMs) / 400.0f);
        float popScale = 2.4f + 0.5f * (float) Math.sin(popT * Math.PI * 0.5);

        int cy = sh / 2 - 10;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(sw / 2.0f, cy);
        context.getMatrices().scale(popScale, popScale);
        context.drawCenteredTextWithShadow(
                this.client.textRenderer,
                "7IX CLIENT",
                0,
                -4,
                (fgAlpha << 24) | 0xFF1E2D
        );
        context.getMatrices().popMatrix();

        // Sleek minimal red progress bar below
        int barW = Math.min(200, sw - 80);
        int barH = 3;
        int bx = (sw - barW) / 2;
        int by = cy + 28;
        int fillW = (int) (barW * Math.min(1.0f, Math.max(0.0f, this.sevenix$smoothProgress)));

        context.fill(bx, by, bx + barW, by + barH, (fgAlpha << 24) | 0x1A0608);
        if (fillW > 0) {
            context.fill(bx, by, bx + fillW, by + barH, (fgAlpha << 24) | 0xFF1E2D);
        }
    }
}
