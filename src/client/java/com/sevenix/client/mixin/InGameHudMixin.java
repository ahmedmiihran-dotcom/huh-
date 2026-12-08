package com.sevenix.client.mixin;

import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void sevenix$hidePumpkinOverlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (ModuleManager.isEnabled("no_pumpkin_overlay") && texture.getPath().contains("pumpkinblur")) {
            ci.cancel();
        }
    }
}
