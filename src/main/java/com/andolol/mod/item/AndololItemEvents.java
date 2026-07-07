package com.andolol.mod.item;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class AndololItemEvents {
    private static final Map<UUID, SoulBurnSource> SOUL_BURNS = new HashMap<>();
    private static final Map<UUID, ThunderSource> THUNDER_BOLTS = new HashMap<>();
    private static final Map<UUID, ThunderSource> THUNDER_STRIKES = new HashMap<>();
    private static final EquipmentSlot[] TRACKED_EQUIPMENT_SLOTS = {
            EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };
    private static boolean registered;

    private AndololItemEvents() {
    }

    public static void register() {
        if (registered) {
            return;
        }

        ServerTickEvents.END_SERVER_TICK.register(AndololItemEvents::onServerTick);
        ServerTickEvents.END_LEVEL_TICK.register(AndololItemEvents::onLevelTick);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(AndololItemEvents::afterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(AndololItemEvents::afterDeath);
        PlayerBlockBreakEvents.AFTER.register(AndololItemEvents::afterBlockBreak);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            MasteryData.init(server);
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            MasteryData.save();
        });
        registered = true;
    }

    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        AndololItemData.ensureProgression(stack);
        if (!AndololItemData.hasProgression(stack)) {
            return;
        }

        int level = AndololItemData.getLevel(stack);
        int xp = AndololItemData.getXp(stack);
        int tier = AndololItemData.getTier(stack);

        if (tier > 0) {
            tooltip.add(Component.translatable("tooltip.andolol.tier", tier).withStyle(ChatFormatting.GOLD));
        }
        int rarity = AndololItemData.getRarity(stack);
        if (rarity > 0) {
            ChatFormatting rarityColor = switch (rarity) {
                case 1 -> ChatFormatting.BLUE;
                case 2 -> ChatFormatting.LIGHT_PURPLE;
                case 3 -> ChatFormatting.RED;
                default -> ChatFormatting.GRAY;
            };
            tooltip.add(Component.translatable("tooltip.andolol.rarity", Component.translatable("rarity.andolol." + rarity)).withStyle(rarityColor));
        }
        int element = AndololItemData.getElement(stack);
        if (element > 0) {
            tooltip.add(Component.translatable("tooltip.andolol.element", Component.translatable("element.andolol." + element)).withStyle(AndololItemData.elementColor(element)));
        }
        tooltip.add(Component.translatable("tooltip.andolol.level", level).withStyle(ChatFormatting.GRAY));
        if (AndololItemData.isWorn(stack)) {
            tooltip.add(Component.translatable("tooltip.andolol.worn").withStyle(ChatFormatting.RED));
        }
        double damageBonus = AndololItemData.weaponDamageBonus(stack);
        if (damageBonus > 0.0D) {
            tooltip.add(Component.translatable("tooltip.andolol.weapon_bonus", formatBonus(damageBonus)).withStyle(ChatFormatting.DARK_GRAY));
        }
        float miningMultiplier = AndololItemData.miningSpeedMultiplier(stack);
        if (miningMultiplier > 1.0F) {
            tooltip.add(Component.translatable("tooltip.andolol.mining_bonus", Math.round((miningMultiplier - 1.0F) * 100.0F)).withStyle(ChatFormatting.DARK_GRAY));
        }
        float attackSpeed = AndololItemData.attackSpeedBonus(stack);
        if (attackSpeed > 0.0F) {
            tooltip.add(Component.translatable("tooltip.andolol.attack_speed", Math.round(attackSpeed * 100.0F)).withStyle(ChatFormatting.DARK_GRAY));
        }
        float armorReduction = AndololItemData.armorDamageReduction(stack);
        if (armorReduction > 0.0F) {
            tooltip.add(Component.translatable("tooltip.andolol.armor_bonus", Math.round(armorReduction * 100.0F)).withStyle(ChatFormatting.DARK_GRAY));
        }
        {
            tooltip.add(Component.translatable("tooltip.andolol.xp", xp, AndololItemData.xpForNextLevel(level)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public static boolean keepWornInsteadOfBreaking(ItemStack stack, int newDamage, ServerPlayer player) {
        if (stack.isEmpty() || !stack.isDamageableItem() || newDamage < stack.getMaxDamage()) {
            return false;
        }

        AndololItemData.ensureProgression(stack);
        if (!AndololItemData.hasProgression(stack)) {
            return false;
        }

        boolean wasWorn = AndololItemData.isWorn(stack);
        stack.setDamageValue(Math.max(0, stack.getMaxDamage() - 1));
        AndololItemData.updateWornState(stack);
        if (player != null) {
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            if (!wasWorn && AndololItemData.isWorn(stack)) {
                player.sendOverlayMessage(Component.translatable("message.andolol.worn", stack.getHoverName()));
                player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.35F, 1.65F);
            }
        }
        return true;
    }

    public static float miningSpeed(Player player, float originalSpeed) {
        ItemStack tool = player.getMainHandItem();
        AndololItemData.ensureProgression(tool);
        float multiplier = AndololItemData.miningSpeedMultiplier(tool);
        float speed = multiplier > 1.0F ? originalSpeed * multiplier : originalSpeed;
        float masteryBonus = 1.0F + MasteryData.miningSpeedBonus(player);
        return speed * masteryBonus;
    }

    public static void afterBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (player.isSpectator() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ItemStack tool = serverPlayer.getMainHandItem();
        if (!AndololItemData.hasProgression(tool) || !AndololItemData.isToolLike(tool)) {
            return;
        }
        int xp = Math.max(1, (int)Math.ceil(state.getDestroySpeed(level, pos) * 2.0D));
        AndololItemData.addXp(tool, xp);
        MasteryData.addBlocksBroken(player, 1);
    }

    public static float modifyIncomingDamage(LivingEntity victim, ServerLevel level, DamageSource source, float amount) {
        SoulBurnSource soulBurn = SOUL_BURNS.get(victim.getUUID());
        if (soulBurn != null && isFireTick(source) && victim.level().getGameTime() <= soulBurn.expiresAt()) {
            amount *= 2.0F;
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer player) {
            ItemStack weapon = weaponFromDamageSource(player, source);
            AndololItemData.ensureProgression(weapon);
            double bonus = AndololItemData.weaponDamageBonus(weapon);
            if (bonus > 0.0D) {
                amount += (float)bonus;
            }

            float masteryBonus = 1.0F + MasteryData.combatDamageBonus(player) + MasteryData.slayerDamageBonus(player);
            amount *= masteryBonus;

            if (isDirectPlayerAttack(source)) {
                applyStrongArm(player, weapon);
                applySoulFireAspect(player, victim, weapon);
                applyThunder(player, victim, weapon, source);
                applyElementEffects(player, victim, weapon);
                amount += applySetBonusDamage(player);
            }
            addXp(player, weapon, Math.max(1, Math.round(amount)));
            MasteryData.addDamageDealt(player, amount);
        }

        if (victim instanceof Player player) {
            float totalReduction = 0.0F;
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack armor = player.getItemBySlot(slot);
                AndololItemData.ensureProgression(armor);
                totalReduction += AndololItemData.armorDamageReduction(armor);
            }

            totalReduction = Math.min(0.24F, totalReduction);
            if (totalReduction > 0.0F) {
                amount *= 1.0F - totalReduction;
            }
            amount *= 1.0F - setBonusDR(player);
            amount *= 1.0F - MasteryData.fortitudeDRBonus(player);

            MasteryData.addDamageTaken(player, amount);
        }

        return amount;
    }

    public static boolean onThunderHit(Entity entity, ServerLevel level, LightningBolt lightning) {
        ThunderSource thunderSource = THUNDER_BOLTS.get(lightning.getUUID());
        if (thunderSource == null || level.getGameTime() > thunderSource.expiresAt()) {
            return false;
        }

        if (entity instanceof LivingEntity living) {
            THUNDER_STRIKES.put(living.getUUID(), thunderSource);
        }

        return entity instanceof ServerPlayer player && player.getUUID().equals(thunderSource.attackerId());
    }

    private static void onServerTick(MinecraftServer server) {
        long gameTime = overworldTime(server);
        cleanupLightningData(gameTime);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean changed = false;
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                changed |= tickProgressionStack(stack, player.level().getGameTime());
            }
            for (EquipmentSlot slot : TRACKED_EQUIPMENT_SLOTS) {
                changed |= tickProgressionStack(player.getItemBySlot(slot), player.level().getGameTime());
            }

            if (changed) {
                player.getInventory().setChanged();
                player.containerMenu.broadcastChanges();
            }
        }
    }

    private static void onLevelTick(ServerLevel level) {
        long gameTime = level.getGameTime();
        Iterator<Map.Entry<UUID, SoulBurnSource>> iterator = SOUL_BURNS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, SoulBurnSource> entry = iterator.next();
            SoulBurnSource soulBurn = entry.getValue();
            if (gameTime > soulBurn.expiresAt()) {
                iterator.remove();
                continue;
            }

            Entity entity = level.getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity living) || living.getRemainingFireTicks() <= 0 || living.isDeadOrDying()) {
                iterator.remove();
                continue;
            }

            if (gameTime % 5L == 0L) {
                level.sendParticles(
                        ParticleTypes.SOUL_FIRE_FLAME,
                        living.getX(),
                        living.getY() + living.getBbHeight() * 0.55D,
                        living.getZ(),
                        6,
                        living.getBbWidth() * 0.35D,
                        living.getBbHeight() * 0.25D,
                        living.getBbWidth() * 0.35D,
                        0.015D
                );
            }
        }
    }

    private static void afterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked) {
        if (damageTaken <= 0.0F || entity.level().isClientSide()) {
            return;
        }

        if (entity instanceof ServerPlayer player) {
            int xp = Math.max(1, Math.round(damageTaken * 1.5F));
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                addXp(player, player.getItemBySlot(slot), xp);
            }
        }

        applyLifeSteal(entity, source, damageTaken);
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        Entity killer = source.getEntity();
        if (!(killer instanceof ServerPlayer player)) {
            return;
        }

        ItemStack weapon = weaponFromDamageSource(player, source);
        int xp = Math.max(5, Math.round(entity.getMaxHealth()));
        addXp(player, weapon, xp);
        addXp(player, player.getOffhandItem(), Math.max(1, xp / 3));
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            addXp(player, player.getItemBySlot(slot), Math.max(1, xp / 4));
        }
        MasteryData.addKill(player);
    }

    private static void addXp(ServerPlayer player, ItemStack stack, int amount) {
        int gainedLevels = AndololItemData.addXp(stack, amount);
        if (gainedLevels > 0) {
            player.sendOverlayMessage(Component.translatable("message.andolol.level_up", stack.getHoverName(), AndololItemData.getLevel(stack)));
            player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.25F);
            ((ServerLevel)player.level()).sendParticles(
                    ParticleTypes.ENCHANT,
                    player.getX(),
                    player.getY() + player.getBbHeight() * 0.65D,
                    player.getZ(),
                    10,
                    player.getBbWidth() * 0.35D,
                    player.getBbHeight() * 0.25D,
                    player.getBbWidth() * 0.35D,
                    0.04D
            );
        }
    }

    private static boolean tickProgressionStack(ItemStack stack, long gameTime) {
        boolean changed = AndololItemData.ensureProgression(stack);
        changed |= AndololItemData.updateWornState(stack);
        changed |= AndololItemData.tickAnimatedName(stack, gameTime);
        return changed;
    }

    private static void applySoulFireAspect(ServerPlayer attacker, LivingEntity victim, ItemStack weapon) {
        if (AndololEnchantments.getLevel(weapon, AndololEnchantments.FIRE_ASPECT) < 3) {
            return;
        }

        int lifeStealLevel = AndololEnchantments.getLevel(weapon, AndololEnchantments.LIFE_STEAL);
        victim.igniteForSeconds(12.0F);
        SOUL_BURNS.put(victim.getUUID(), new SoulBurnSource(attacker.getUUID(), lifeStealLevel, victim.level().getGameTime() + 260L));

        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    victim.getX(),
                    victim.getY() + victim.getBbHeight() * 0.5D,
                    victim.getZ(),
                    18,
                    victim.getBbWidth() * 0.4D,
                    victim.getBbHeight() * 0.35D,
                    victim.getBbWidth() * 0.4D,
                    0.035D
            );
        }
    }

    private static void applyLifeSteal(LivingEntity victim, DamageSource source, float damage) {
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer player) {
            int level = AndololEnchantments.getLevel(weaponFromDamageSource(player, source), AndololEnchantments.LIFE_STEAL);
            healFromDamage(player, damage, level);
            return;
        }

        SoulBurnSource soulBurn = SOUL_BURNS.get(victim.getUUID());
        if (soulBurn != null && isFireTick(source) && victim.level().getGameTime() <= soulBurn.expiresAt()) {
            ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(soulBurn.attackerId());
            if (owner != null) {
                healFromDamage(owner, damage, soulBurn.lifeStealLevel());
            }
        }

        ThunderSource thunder = THUNDER_STRIKES.get(victim.getUUID());
        if (thunder != null && source.is(DamageTypes.LIGHTNING_BOLT) && victim.level().getGameTime() <= thunder.expiresAt()) {
            ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(thunder.attackerId());
            if (owner != null) {
                healFromDamage(owner, damage, thunder.lifeStealLevel());
            }
        }
    }

    private static void healFromDamage(ServerPlayer player, float damage, int lifeStealLevel) {
        float ratio = AndololEnchantments.lifeStealRatio(lifeStealLevel);
        if (ratio <= 0.0F || player.isDeadOrDying()) {
            return;
        }

        player.heal(damage * ratio);
    }

    private static boolean isFireTick(DamageSource source) {
        return source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.IN_FIRE);
    }

    private static boolean isDirectPlayerAttack(DamageSource source) {
        return (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.SPEAR)) && source.isDirect();
    }

    private static ItemStack weaponFromDamageSource(ServerPlayer player, DamageSource source) {
        ItemStack weapon = source.getWeaponItem();
        return weapon == null || weapon.isEmpty() ? player.getMainHandItem() : weapon;
    }

    private static String formatBonus(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static void applyStrongArm(ServerPlayer attacker, ItemStack weapon) {
        if (!isStrongArmSpear(weapon)) {
            return;
        }
        if (AndololEnchantments.getLevel(weapon, AndololEnchantments.LUNGE) <= 0) {
            return;
        }

        resetExhaustion(attacker);

        if (attacker.getAbilities().instabuild) {
            return;
        }

        ItemStack mainHand = attacker.getMainHandItem();
        ItemStack durabilityTarget = isStrongArmSpear(mainHand) ? mainHand : weapon;
        if (!durabilityTarget.isEmpty() && durabilityTarget.isDamageableItem()) {
            durabilityTarget.hurtAndBreak(1, attacker, InteractionHand.MAIN_HAND);
        }
    }

    private static void resetExhaustion(ServerPlayer player) {
        try {
            java.lang.reflect.Field exhaustionField = net.minecraft.world.food.FoodData.class.getDeclaredField("exhaustionLevel");
            exhaustionField.setAccessible(true);
            float current = exhaustionField.getFloat(player.getFoodData());
            if (current > 0.0F) {
                exhaustionField.setFloat(player.getFoodData(), 0.0F);
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean isStrongArmSpear(ItemStack stack) {
        return isSpear(stack) && AndololEnchantments.getLevel(stack, AndololEnchantments.STRONG_ARM) > 0;
    }

    private static boolean isSpear(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(holder -> holder.is(ItemTags.SPEARS));
    }

    private static void applyThunder(ServerPlayer attacker, LivingEntity victim, ItemStack weapon, DamageSource source) {
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !source.isDirect()) {
            return;
        }
        if (AndololEnchantments.getLevel(weapon, AndololEnchantments.THUNDER) <= 0) {
            return;
        }
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (lightning == null) {
            return;
        }

        long expiresAt = serverLevel.getGameTime() + 40L;
        int lifeStealLevel = AndololEnchantments.getLevel(weapon, AndololEnchantments.LIFE_STEAL);
        ThunderSource thunderSource = new ThunderSource(attacker.getUUID(), lifeStealLevel, expiresAt);

        lightning.setPos(victim.getX(), victim.getY(), victim.getZ());
        lightning.setCause(attacker);
        THUNDER_BOLTS.put(lightning.getUUID(), thunderSource);
        serverLevel.addFreshEntity(lightning);
    }

    private static int progressionArmorCount(Player player) {
        int count = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            if (!armor.isEmpty() && AndololItemData.hasProgression(armor)) {
                count++;
            }
        }
        return count;
    }

    private static float setBonusDR(Player player) {
        int count = progressionArmorCount(player);
        if (count >= 4) return 0.15F;
        if (count >= 2) return 0.05F;
        return 0.0F;
    }

    private static float applySetBonusDamage(ServerPlayer player) {
        int count = progressionArmorCount(player);
        if (count >= 4) return 2.0F;
        if (count >= 2) return 0.5F;
        return 0.0F;
    }

    private static void applyElementEffects(ServerPlayer attacker, LivingEntity victim, ItemStack weapon) {
        if (victim.isDeadOrDying()) return;
        int element = AndololItemData.getElement(weapon);
        if (element == AndololItemData.ELEMENT_NONE) return;

        if (!(victim.level() instanceof ServerLevel serverLevel)) return;

        switch (element) {
            case AndololItemData.ELEMENT_IGNIS -> {
                int fireAspect = AndololEnchantments.getLevel(weapon, AndololEnchantments.FIRE_ASPECT);
                int seconds = 3 + fireAspect * 3;
                victim.igniteForSeconds(seconds);
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(),
                        8, 0.3D, 0.3D, 0.3D, 0.02D);
            }
            case AndololItemData.ELEMENT_GLACIES -> {
                int duration = 60 + AndololEnchantments.getLevel(weapon, AndololEnchantments.FIRE_ASPECT) * 40;
                victim.setTicksFrozen(victim.getTicksFrozen() + duration);
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(),
                        10, 0.3D, 0.3D, 0.3D, 0.05D);
            }
            case AndololItemData.ELEMENT_FULMEN -> {
                if (attacker.getRandom().nextFloat() < 0.25F) {
                    LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
                    if (lightning != null) {
                        lightning.setPos(victim.getX(), victim.getY(), victim.getZ());
                        lightning.setCause(attacker);
                        serverLevel.addFreshEntity(lightning);
                    }
                }
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(),
                        12, 0.3D, 0.3D, 0.3D, 0.1D);
            }
            case AndololItemData.ELEMENT_VENEFICUS -> {
                int lifeSteal = AndololEnchantments.getLevel(weapon, AndololEnchantments.LIFE_STEAL);
                int amplifier = lifeSteal > 0 ? 1 : 0;
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.POISON, 100, amplifier));
                serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(),
                        8, 0.3D, 0.3D, 0.3D, 0.03D);
            }
        }
    }

    private static void cleanupLightningData(long gameTime) {
        THUNDER_BOLTS.entrySet().removeIf(entry -> gameTime > entry.getValue().expiresAt());
        THUNDER_STRIKES.entrySet().removeIf(entry -> gameTime > entry.getValue().expiresAt());
    }

    private static long overworldTime(MinecraftServer server) {
        ServerLevel level = server.overworld();
        return level == null ? 0L : level.getGameTime();
    }

    private record SoulBurnSource(UUID attackerId, int lifeStealLevel, long expiresAt) {
    }

    private record ThunderSource(UUID attackerId, int lifeStealLevel, long expiresAt) {
    }
}
