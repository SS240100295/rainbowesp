package com.example.rainbowesp.mixin;

import com.example.rainbowesp.Colors;
import com.example.rainbowesp.RainbowEsp;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void rainbowesp$color(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() && RainbowEsp.shouldHighlight(self)) {
            cir.setReturnValue(Colors.get((self.getId() % 20) / 20f) & 0xFFFFFF);
        }
    }

    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void rainbowesp$range(double distance, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() && RainbowEsp.shouldHighlight(self)) cir.setReturnValue(true);
    }
}
