package com.example.rainbowesp.mixin;

import com.example.rainbowesp.RainbowEsp;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Stops mobs in hidden chunk sections from being skipped. */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Redirect(method = "extractVisibleEntities", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;isSectionCompiledAndVisible(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean rainbowesp$hiddenSections(LevelRenderer renderer, BlockPos pos) {
        return RainbowEsp.active || renderer.isSectionCompiledAndVisible(pos);
    }
}
