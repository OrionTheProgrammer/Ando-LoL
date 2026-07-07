package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow
    private double baseDamage;

    @Shadow
    protected abstract boolean isInGround();

    @Unique
    private boolean andolol$lightningBoosted;

    @Unique
    private double andolol$travelDistance;

    @Unique
    private double andolol$baseDamageBeforePinwheel = Double.NaN;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void andolol$tickLightningArrow(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        int level = andolol$lightningArrowsLevel();
        if (level <= 0) {
            return;
        }

        if (!andolol$lightningBoosted) {
            Vec3 movement = arrow.getDeltaMovement();
            arrow.setDeltaMovement(movement.scale(1.0D + level * 0.18D));
            andolol$lightningBoosted = true;
        }

        if (!isInGround() && arrow.level() instanceof ServerLevel serverLevel && arrow.tickCount % 2 == 0) {
            serverLevel.sendParticles(
                    ParticleTypes.ELECTRIC_SPARK,
                    arrow.getX(),
                    arrow.getY(),
                    arrow.getZ(),
                    2,
                    0.05D,
                    0.05D,
                    0.05D,
                    0.0D
            );
        }
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void andolol$trackPinwheelDistance(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        if (!isInGround() && andolol$pinwheelLevel() > 0) {
            andolol$travelDistance += arrow.getDeltaMovement().length();
        }
    }

    @Inject(method = "getDefaultGravity()D", at = @At("HEAD"), cancellable = true)
    private void andolol$removeLightningArrowGravity(CallbackInfoReturnable<Double> cir) {
        if (andolol$lightningArrowsLevel() > 0) {
            cir.setReturnValue(0.0D);
        }
    }

    @Inject(method = "getAirDrag()F", at = @At("HEAD"), cancellable = true)
    private void andolol$removeLightningArrowDrag(CallbackInfoReturnable<Float> cir) {
        if (andolol$lightningArrowsLevel() > 0) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V", at = @At("HEAD"))
    private void andolol$onHitEntity(EntityHitResult hit, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow)(Object)this;

        andolol$applyPinwheelDamage(hit, arrow);
        andolol$applyLightningStrike(hit, arrow);
    }

    @Unique
    private void andolol$applyPinwheelDamage(EntityHitResult hit, AbstractArrow arrow) {
        int level = andolol$pinwheelLevel();
        if (level <= 0) {
            return;
        }

        if (Double.isNaN(andolol$baseDamageBeforePinwheel)) {
            andolol$baseDamageBeforePinwheel = baseDamage;
        } else {
            baseDamage = andolol$baseDamageBeforePinwheel;
        }

        double speed = arrow.getDeltaMovement().length();
        double bonus = Math.min(18.0D, (andolol$travelDistance * 0.035D + speed * 1.25D) * level);
        baseDamage += bonus;
        andolol$travelDistance = 0.0D;

        if (arrow.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    hit.getEntity().getX(),
                    hit.getEntity().getY() + hit.getEntity().getBbHeight() * 0.5D,
                    hit.getEntity().getZ(),
                    12,
                    hit.getEntity().getBbWidth() * 0.3D,
                    hit.getEntity().getBbHeight() * 0.3D,
                    hit.getEntity().getBbWidth() * 0.3D,
                    0.06D
            );
        }
    }

    @Unique
    private void andolol$applyLightningStrike(EntityHitResult hit, AbstractArrow arrow) {
        int level = andolol$lightningArrowsLevel();
        if (level <= 0) {
            return;
        }
        if (!(arrow.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (lightning == null) {
            return;
        }

        lightning.setPos(hit.getEntity().getX(), hit.getEntity().getY(), hit.getEntity().getZ());
        lightning.setCause(arrow.getEffectSource() instanceof ServerPlayer player ? player : null);
        serverLevel.addFreshEntity(lightning);
    }

    @Unique
    private int andolol$lightningArrowsLevel() {
        if (!andolol$isBowOrCrossbowSource()) {
            return 0;
        }
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        return AndololEnchantments.getLevel(arrow.getWeaponItem(), AndololEnchantments.LIGHTNING_ARROWS);
    }

    @Unique
    private int andolol$pinwheelLevel() {
        if (!andolol$isBowOrCrossbowSource()) {
            return 0;
        }
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        return AndololEnchantments.getLevel(arrow.getWeaponItem(), AndololEnchantments.PINWHEEL);
    }

    @Unique
    private boolean andolol$isBowOrCrossbowSource() {
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        ItemStack weapon = arrow.getWeaponItem();
        return weapon != null && !weapon.isEmpty() && (weapon.getItem() == Items.BOW || weapon.getItem() == Items.CROSSBOW);
    }
}
