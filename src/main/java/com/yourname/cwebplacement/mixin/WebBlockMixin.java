package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
public abstract class WebBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void cwebplacement$noCobwebSlow(BlockState state, Level level, BlockPos pos, Entity entity,
                                            InsideBlockEffectApplier applier, boolean precise, CallbackInfo ci) {
        if (ModConfig.get().noCobwebSlowEnabled) {
            ci.cancel();
        }
    }
}
