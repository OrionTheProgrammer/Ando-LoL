package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololItemData;
import com.andolol.mod.item.AndololItemEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F", at = @At("RETURN"), cancellable = true)
    private void andolol$applyMiningProgression(BlockState state, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(AndololItemEvents.miningSpeed((Player)(Object)this, cir.getReturnValue()));
    }

    @Inject(method = "getCurrentItemAttackStrengthDelay", at = @At("RETURN"), cancellable = true)
    private void andolol$applyAttackSpeed(CallbackInfoReturnable<Integer> cir) {
        Player player = (Player)(Object)this;
        int original = cir.getReturnValue();
        float bonus = AndololItemData.attackSpeedBonus(player.getMainHandItem());
        if (bonus > 0.0F && original > 0) {
            cir.setReturnValue(Math.max(1, Math.round(original / (1.0F + bonus))));
        }
    }
}
