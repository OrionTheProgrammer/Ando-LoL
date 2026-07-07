package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololItemEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "thunderHit", at = @At("HEAD"), cancellable = true)
    private void andolol$protectThunderOwner(ServerLevel level, LightningBolt lightningBolt, CallbackInfo ci) {
        if (AndololItemEvents.onThunderHit((Entity)(Object)this, level, lightningBolt)) {
            ci.cancel();
        }
    }
}
