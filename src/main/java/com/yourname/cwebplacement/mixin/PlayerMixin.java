package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.ModConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Redirect(method = "getDestroySpeed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean cwebplacement$suppressAirMiningPenalty(Player player) {
        return ModConfig.get().noAirMiningPenaltyEnabled || player.onGround();
    }
}
