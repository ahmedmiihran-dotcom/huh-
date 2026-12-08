package com.sevenix.client.mixin;

import com.sevenix.client.gui.SevenIxTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void sevenix$replaceTitleScreen(CallbackInfo ci) {
        if (SevenIxTitleScreen.bypassVanillaOnce) {
            SevenIxTitleScreen.bypassVanillaOnce = false;
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && !(mc.currentScreen instanceof SevenIxTitleScreen)) {
            mc.setScreen(new SevenIxTitleScreen());
            ci.cancel();
        }
    }
}
