package com.sevenix.client.mixin;

import com.sevenix.client.combat.CombatTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void sevenix$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS && this.client.currentScreen == null) {
            if (input.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                CombatTracker.recordLeftClick();
            } else if (input.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                CombatTracker.recordRightClick();
            }
        }
    }
}
