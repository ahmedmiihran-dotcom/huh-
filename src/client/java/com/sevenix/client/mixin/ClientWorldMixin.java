package com.sevenix.client.mixin;

import com.sevenix.client.module.ModuleManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void sevenix$customTime(CallbackInfoReturnable<Long> cir) {
        if (ModuleManager.isEnabled("time_changer")) {
            cir.setReturnValue(6000L);
        }
    }
}
