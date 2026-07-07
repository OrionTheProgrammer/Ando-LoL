package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololItemEvents;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "applyDamage", at = @At("HEAD"), cancellable = true)
    private void andolol$keepWornInsteadOfBreaking(int newDamage, ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
        ItemStack stack = (ItemStack)(Object)this;
        if (AndololItemEvents.keepWornInsteadOfBreaking(stack, newDamage, player)) {
            ci.cancel();
        }
    }
}
