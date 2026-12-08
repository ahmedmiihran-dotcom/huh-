package com.sevenix.client.mixin;

import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void sevenix$applyZoomFov(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.currentZoomScale < 0.99) {
            cir.setReturnValue((float) (cir.getReturnValue() * ModuleManager.currentZoomScale));
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void sevenix$noHurtCamera(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (ModuleManager.isEnabled("no_hurt_camera") || ModuleManager.isEnabled("no_camera_shake")) {
            ci.cancel();
        }
    }
}
