package com.example.rainbowesp.mixin;

import com.example.rainbowesp.RainbowEsp;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Uses the vanilla glowing outline, which is already visible through walls. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void rainbowesp$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (RainbowEsp.shouldHighlight(entity)) cir.setReturnValue(true);
    }
}
