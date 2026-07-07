package com.andolol.mod.item;

import com.andolol.mod.AndololMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class AndololEnchantments {
    public static final Identifier FIRE_ASPECT = Identifier.withDefaultNamespace("fire_aspect");
    public static final Identifier LUNGE = Identifier.withDefaultNamespace("lunge");
    public static final Identifier LIFE_STEAL = Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "life_steal");
    public static final Identifier THUNDER = Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "thunder");
    public static final Identifier STRONG_ARM = Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "brazo_fuerte");
    public static final Identifier LIGHTNING_ARROWS = Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "flechas_relampago");
    public static final Identifier PINWHEEL = Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "peonza");

    private AndololEnchantments() {
    }

    public static int getLevel(ItemStack stack, Identifier enchantmentId) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }

        ItemEnchantments enchantments = stack.getEnchantments();
        int bestLevel = 0;
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<net.minecraft.core.Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(enchantmentId)) {
                bestLevel = Math.max(bestLevel, entry.getIntValue());
            }
        }
        return bestLevel;
    }

    public static float lifeStealRatio(int level) {
        return switch (level) {
            case 1 -> 0.25F;
            case 2 -> 0.35F;
            case 3 -> 0.45F;
            default -> level >= 4 ? 0.60F : 0.0F;
        };
    }
}
