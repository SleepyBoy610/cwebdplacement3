package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.ModConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cobwebs (and similar blocks) slow entities through makeStuckInBlock; skip it for the local player. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"), cancellable = true)
    private void cwebplacement$noCobwebSlow(BlockState state, Vec3 multiplier, CallbackInfo ci) {
        // Only skip the slowdown while standing/walking in a web. Falling into one (not on
        // the ground yet) keeps vanilla behaviour: it slows and catches you.
        if (ModConfig.get().noCobwebSlowEnabled && state.is(Blocks.COBWEB)
                && (Object) this instanceof LocalPlayer player && player.onGround()) {
            ci.cancel();
        }
    }
}
