package com.sevenix.client.mixin;

import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void sevenix$fullbright(CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.isEnabled("fullbright")) {
            cir.setReturnValue(15.0f);
        }
    }
}
