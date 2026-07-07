package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololItemEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float andolol$modifyIncomingDamage(float amount, ServerLevel level, DamageSource source) {
        return AndololItemEvents.modifyIncomingDamage((LivingEntity)(Object)this, level, source, amount);
    }
}
