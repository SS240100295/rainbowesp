package com.example.rainbowesp.mixin;

import com.example.rainbowesp.RainbowEsp;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the built-in single-player server send entities out to your full render distance.
 * Vanilla still caps this value by the view distance.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public class TrackedEntityMixin {
    @Inject(method = "getEffectiveRange", at = @At("HEAD"), cancellable = true)
    private void rainbowesp$farTracking(CallbackInfoReturnable<Integer> cir) {
        if (RainbowEsp.active) cir.setReturnValue(32 * 16);
    }
}
