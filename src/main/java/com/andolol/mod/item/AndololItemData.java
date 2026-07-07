package com.andolol.mod.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.Equippable;
import com.andolol.mod.registry.ModItems;

public final class AndololItemData {
    private static final String ROOT = "Andolol";
    public static final int MIN_ANIMATION_INTERVAL = 2;
    public static final int MAX_ANIMATION_INTERVAL = 200;
    public static final int MAX_LORE_LINES = 4;
    public static final int MAX_ANIMATION_FRAMES = 8;
    private static final double WORN_ATTRIBUTE_MULTIPLIER = 0.25D;
    private static final int BASE_XP_COST = 20;
    private static final int XP_COST_PER_LEVEL = 12;
    private static final double WEAPON_DAMAGE_PER_LEVEL = 0.5D;
    private static final double MINING_SPEED_PER_LEVEL = 0.05D;
    private static final double ATTACK_SPEED_PER_LEVEL = 0.04D;
    private static final double ARMOR_REDUCTION_PER_LEVEL = 0.01D;
    private static final double TIER_DAMAGE_MULTIPLIER = 0.5D;
    private static final double TIER_SPEED_MULTIPLIER = 0.5D;
    private static final double TIER_ATTACK_SPEED_MULTIPLIER = 0.5D;
    private static final double TIER_ARMOR_MULTIPLIER = 0.5D;
    private static final int RARITY_COMMON = 0;
    private static final int RARITY_RARE = 1;
    private static final int RARITY_EPIC = 2;
    private static final int RARITY_LEGENDARY = 3;
    private static final double[] RARITY_MULTIPLIERS = {1.0D, 1.5D, 2.5D, 4.0D};
    public static final int ELEMENT_NONE = 0;
    public static final int ELEMENT_IGNIS = 1;
    public static final int ELEMENT_GLACIES = 2;
    public static final int ELEMENT_FULMEN = 3;
    public static final int ELEMENT_VENEFICUS = 4;
    private static final String[] ELEMENT_NAMES = {"", "Ignis", "Glacies", "Fulmen", "Veneficus"};
    private static final ChatFormatting[] ELEMENT_COLORS = {null, ChatFormatting.RED, ChatFormatting.AQUA, ChatFormatting.YELLOW, ChatFormatting.DARK_GREEN};

    private AndololItemData() {
    }

    public static void applyCustomization(ItemStack stack, String name, String lore, String frames, int intervalTicks) {
        if (stack.isEmpty()) {
            return;
        }

        ensureProgression(stack);
        CompoundTag customData = getCustomData(stack);
        CompoundTag root = customData.getCompoundOrEmpty(ROOT);

        List<String> animationFrames = parseFrames(frames);
        if (animationFrames.size() > 1) {
            saveAnimation(stack, root, animationFrames, intervalTicks);
            stack.set(DataComponents.CUSTOM_NAME, parseLegacy(animationFrames.get(0)));
        } else if (!name.isBlank()) {
            clearAnimation(root);
            root.putString("CustomNameRaw", name);
            stack.set(DataComponents.CUSTOM_NAME, parseLegacy(name));
        }

        if (!lore.isBlank()) {
            applyLore(stack, root, lore);
        }

        customData.put(ROOT, root);
        setCustomData(stack, customData);
    }

    public static void clearCustomization(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        stack.remove(DataComponents.CUSTOM_NAME);
        removeLore(stack);
        CompoundTag tag = getCustomData(stack);
        if (!tag.contains(ROOT)) {
            ensureProgression(stack);
            return;
        }

        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        root.remove("AnimatedName");
        root.remove("NameFrames");
        root.remove("NameInterval");
        root.remove("FrameIndex");
        root.remove("CustomNameRaw");
        root.remove("LoreRaw");
        ensureProgression(stack);

        if (!isLolGear(stack) && root.size() <= 3) {
            tag.remove(ROOT);
        } else {
            tag.put(ROOT, root);
        }
        if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            setCustomData(stack, tag);
        }
    }

    public static boolean ensureProgression(ItemStack stack) {
        if (!isLolGear(stack)) {
            return false;
        }

        CompoundTag tag = getCustomData(stack);
        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        boolean changed = false;
        if (!root.getBooleanOr("ProgressionEnabled", false)) {
            root.putBoolean("ProgressionEnabled", true);
            changed = true;
        }
        if (!root.contains("Level")) {
            root.putInt("Level", 1);
            changed = true;
        }
        if (!root.contains("Xp")) {
            root.putInt("Xp", 0);
            changed = true;
        }
        if (!root.getBooleanOr("VanillaLol", false)) {
            root.putBoolean("VanillaLol", true);
            changed = true;
        }
        if (!root.contains("Tier")) {
            root.putInt("Tier", 0);
            changed = true;
        }
        if (!root.contains("Rarity")) {
            root.putInt("Rarity", 0);
            changed = true;
        }
        if (!root.contains("Element")) {
            root.putInt("Element", 0);
            changed = true;
        }

        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId != null && !itemId.toString().equals(root.getStringOr("OriginItem", ""))) {
            root.putString("OriginItem", itemId.toString());
            changed = true;
        }

        if (changed) {
            tag.put(ROOT, root);
            setCustomData(stack, tag);
        }

        return changed;
    }

    public static boolean hasProgression(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root != null && root.getBooleanOr("ProgressionEnabled", false);
    }

    public static int getLevel(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root == null ? 0 : Math.max(1, root.getIntOr("Level", 1));
    }

    public static int getXp(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root == null ? 0 : Math.max(0, root.getIntOr("Xp", 0));
    }

    public static int getTier(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root == null ? 0 : Math.max(0, root.getIntOr("Tier", 0));
    }

    public static void setTier(ItemStack stack, int tier) {
        if (stack.isEmpty()) return;
        ensureProgression(stack);
        CompoundTag tag = getCustomData(stack);
        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        root.putInt("Tier", Math.max(0, tier));
        tag.put(ROOT, root);
        setCustomData(stack, tag);
    }

    public static double tierBonus(int tier) {
        return 1.0D + tier * 0.5D;
    }

    public static int getRarity(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root == null ? 0 : Math.max(0, Math.min(3, root.getIntOr("Rarity", 0)));
    }

    public static void setRarity(ItemStack stack, int rarity) {
        if (stack.isEmpty()) return;
        ensureProgression(stack);
        CompoundTag tag = getCustomData(stack);
        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        root.putInt("Rarity", Math.max(0, Math.min(3, rarity)));
        tag.put(ROOT, root);
        setCustomData(stack, tag);
    }

    public static double rarityMultiplier(int rarity) {
        return RARITY_MULTIPLIERS[Math.max(0, Math.min(3, rarity))];
    }

    public static int getElement(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root == null ? 0 : Math.max(0, Math.min(4, root.getIntOr("Element", 0)));
    }

    public static void setElement(ItemStack stack, int element) {
        if (stack.isEmpty()) return;
        ensureProgression(stack);
        CompoundTag tag = getCustomData(stack);
        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        root.putInt("Element", Math.max(0, Math.min(4, element)));
        tag.put(ROOT, root);
        setCustomData(stack, tag);
    }

    public static String elementName(int element) {
        return element >= 0 && element < ELEMENT_NAMES.length ? ELEMENT_NAMES[element] : "";
    }

    public static ChatFormatting elementColor(int element) {
        return element >= 0 && element < ELEMENT_COLORS.length ? ELEMENT_COLORS[element] : null;
    }

    public static int rollRarityUpgrade(int currentRarity) {
        if (currentRarity >= 3) return currentRarity;
        double chance = switch (currentRarity) {
            case 0 -> 0.20;
            case 1 -> 0.10;
            case 2 -> 0.03;
            default -> 0.0;
        };
        return Math.random() < chance ? currentRarity + 1 : currentRarity;
    }

    public static int xpForNextLevel(int level) {
        return BASE_XP_COST + Math.max(1, level) * XP_COST_PER_LEVEL;
    }

    public static boolean isWorn(ItemStack stack) {
        CompoundTag root = getRoot(stack);
        return root != null && root.getBooleanOr("Worn", false);
    }

    public static boolean updateWornState(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem() || !hasProgression(stack)) {
            return false;
        }

        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 1) {
            return setWorn(stack, false);
        }

        if (maxDamage <= 2) {
            return setWorn(stack, false);
        }

        int triggerDamage = maxDamage - 1;
        int wornDamage = Math.max(0, maxDamage - 2);
        int repairedDamage = Math.max(0, wornDamage - 1);
        int currentDamage = stack.getDamageValue();
        boolean changed = false;

        if (currentDamage >= triggerDamage) {
            if (currentDamage != wornDamage) {
                stack.setDamageValue(wornDamage);
                changed = true;
            }
            return setWorn(stack, true) || changed;
        }

        if (isWorn(stack) && currentDamage <= repairedDamage) {
            changed |= setWorn(stack, false);
        }
        return changed;
    }

    public static double weaponDamageBonus(ItemStack stack) {
        if (!hasProgression(stack) || !isWeaponLike(stack)) {
            return 0.0D;
        }
        double bonus = Math.max(0, getLevel(stack) - 1) * WEAPON_DAMAGE_PER_LEVEL;
        bonus *= tierBonus(getTier(stack));
        bonus *= rarityMultiplier(getRarity(stack));
        return isWorn(stack) ? bonus * WORN_ATTRIBUTE_MULTIPLIER : bonus;
    }

    public static float miningSpeedMultiplier(ItemStack stack) {
        if (!hasProgression(stack) || !isToolLike(stack)) {
            return 1.0F;
        }
        double bonus = Math.max(0, getLevel(stack) - 1) * MINING_SPEED_PER_LEVEL;
        bonus *= tierBonus(getTier(stack));
        bonus *= rarityMultiplier(getRarity(stack));
        return 1.0F + (float)(isWorn(stack) ? bonus * WORN_ATTRIBUTE_MULTIPLIER : bonus);
    }

    public static float attackSpeedBonus(ItemStack stack) {
        if (!hasProgression(stack) || !isWeaponLike(stack)) {
            return 0.0F;
        }
        double bonus = Math.max(0, getLevel(stack) - 1) * ATTACK_SPEED_PER_LEVEL;
        bonus *= tierBonus(getTier(stack));
        bonus *= rarityMultiplier(getRarity(stack));
        return (float)(isWorn(stack) ? bonus * WORN_ATTRIBUTE_MULTIPLIER : bonus);
    }

    public static float armorDamageReduction(ItemStack stack) {
        if (!hasProgression(stack) || !isArmorLike(stack)) {
            return 0.0F;
        }
        double reduction = Math.max(0, getLevel(stack) - 1) * ARMOR_REDUCTION_PER_LEVEL;
        reduction *= tierBonus(getTier(stack));
        reduction *= rarityMultiplier(getRarity(stack));
        return (float)(isWorn(stack) ? reduction * WORN_ATTRIBUTE_MULTIPLIER : reduction);
    }

    public static int addXp(ItemStack stack, int amount) {
        ensureProgression(stack);
        if (stack.isEmpty() || amount <= 0 || !hasProgression(stack)) {
            return 0;
        }

        CompoundTag tag = getCustomData(stack);
        CompoundTag root = tag.getCompoundOrEmpty(ROOT);
        int oldLevel = Math.max(1, root.getIntOr("Level", 1));
        int level = oldLevel;
        int xp = Math.max(0, root.getIntOr("Xp", 0)) + amount;

        while (xp >= xpForNextLevel(level)) {
            xp -= xpForNextLevel(level);
            level++;
        }

        root.putInt("Level", level);
        root.putInt("Xp", xp);
        tag.put(ROOT, root);
        setCustomData(stack, tag);
        return level - oldLevel;
    }

    public static boolean tickAnimatedName(ItemStack stack, long gameTime) {
        CompoundTag root = getRoot(stack);
        if (root == null || !root.getBooleanOr("AnimatedName", false)) {
            return false;
        }

        ListTag frames = root.getListOrEmpty("NameFrames");
        if (frames.size() < 2) {
            return false;
        }

        int interval = Math.max(2, root.getIntOr("NameInterval", 12));
        int frameIndex = (int) ((gameTime / interval) % frames.size());
        if (root.getIntOr("FrameIndex", -1) == frameIndex && stack.has(DataComponents.CUSTOM_NAME)) {
            return false;
        }

        root.putInt("FrameIndex", frameIndex);
        setRoot(stack, root);
        stack.set(DataComponents.CUSTOM_NAME, parseLegacy(frames.getStringOr(frameIndex, "")));
        return true;
    }

    public static Component parseLegacy(String input) {
        MutableComponent result = Component.empty();
        Style style = Style.EMPTY;

        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);
            if (current == '&' && i + 1 < input.length()) {
                ChatFormatting formatting = ChatFormatting.getByCode(input.charAt(i + 1));
                if (formatting != null) {
                    style = applyFormatting(style, formatting);
                    i++;
                    continue;
                }
            }

            result.append(Component.literal(String.valueOf(current)).withStyle(style));
        }

        return result;
    }

    private static Style applyFormatting(Style style, ChatFormatting formatting) {
        if (formatting == ChatFormatting.RESET) {
            return Style.EMPTY;
        }
        if (isColor(formatting)) {
            return Style.EMPTY.withColor(formatting);
        }
        return style.applyFormat(formatting);
    }

    private static boolean isColor(ChatFormatting formatting) {
        return switch (formatting) {
            case BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY,
                    DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE -> true;
            default -> false;
        };
    }

    private static void saveAnimation(ItemStack stack, CompoundTag root, List<String> frames, int intervalTicks) {
        ListTag frameTag = new ListTag();
        for (String frame : frames) {
            frameTag.add(StringTag.valueOf(frame));
        }

        root.putBoolean("AnimatedName", true);
        root.put("NameFrames", frameTag);
        root.putInt("NameInterval", clampAnimationInterval(intervalTicks));
        root.putInt("FrameIndex", -1);
        root.putString("CustomNameRaw", frames.get(0));
    }

    private static void clearAnimation(CompoundTag root) {
        root.remove("AnimatedName");
        root.remove("NameFrames");
        root.remove("NameInterval");
        root.remove("FrameIndex");
    }

    private static void applyLore(ItemStack stack, CompoundTag root, String rawLore) {
        List<String> lines = parseLore(rawLore);
        if (lines.isEmpty()) {
            root.remove("LoreRaw");
            removeLore(stack);
            return;
        }

        root.putString("LoreRaw", rawLore);

        List<Component> loreComponents = new ArrayList<>();
        for (String line : lines) {
            loreComponents.add(parseLegacy(line));
        }

        stack.set(DataComponents.LORE, new ItemLore(loreComponents));
    }

    private static void removeLore(ItemStack stack) {
        stack.remove(DataComponents.LORE);
    }

    public static List<String> parseLore(String lore) {
        List<String> lines = new ArrayList<>();
        for (String line : lore.split("\\|")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                lines.add(trimmed);
                if (lines.size() >= MAX_LORE_LINES) {
                    break;
                }
            }
        }
        return lines;
    }

    public static List<String> parseFrames(String frames) {
        List<String> values = new ArrayList<>();
        for (String frame : frames.split("\\|")) {
            String trimmed = frame.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
                if (values.size() >= MAX_ANIMATION_FRAMES) {
                    break;
                }
            }
        }
        return values;
    }

    private static boolean isLolGear(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        Item item = stack.getItem();
        Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
        if (itemId == null || !"minecraft".equals(itemId.getNamespace())) {
            return false;
        }

        return isWeaponLike(stack)
                || isToolLike(stack)
                || isArmorLike(stack)
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof TridentItem
                || item instanceof ShieldItem
                || item instanceof FishingRodItem
                || item instanceof ShearsItem
                || item == ModItems.VORPAL_EDGE
                || item == ModItems.ETERNAL_BOW
                || item == ModItems.DAWN_HAMMER
                || item == ModItems.VOID_SHIELD;
    }

    private static boolean isWeaponLike(ItemStack stack) {
        Item item = stack.getItem();
        return stack.has(DataComponents.WEAPON)
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof TridentItem
                || item == ModItems.VORPAL_EDGE
                || item == ModItems.DAWN_HAMMER;
    }

    public static boolean isToolLike(ItemStack stack) {
        Item item = stack.getItem();
        return stack.has(DataComponents.TOOL)
                || item instanceof FishingRodItem
                || item instanceof ShearsItem
                || item == ModItems.DAWN_HAMMER;
    }

    private static boolean isArmorLike(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return false;
        }

        EquipmentSlot slot = equippable.slot();
        return slot == EquipmentSlot.HEAD
                || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.LEGS
                || slot == EquipmentSlot.FEET;
    }

    public static boolean hasCustomization(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        if (stack.has(DataComponents.CUSTOM_NAME) || stack.has(DataComponents.LORE)) {
            return true;
        }

        CompoundTag root = getRoot(stack);
        return root != null && (root.contains("AnimatedName")
                || root.contains("NameFrames")
                || root.contains("CustomNameRaw")
                || root.contains("LoreRaw"));
    }

    public static int clampAnimationInterval(int intervalTicks) {
        return Math.max(MIN_ANIMATION_INTERVAL, Math.min(MAX_ANIMATION_INTERVAL, intervalTicks));
    }

    private static boolean setWorn(ItemStack stack, boolean worn) {
        CompoundTag root = getRoot(stack);
        if (root == null || root.getBooleanOr("Worn", false) == worn) {
            return false;
        }

        root.putBoolean("Worn", worn);
        setRoot(stack, root);
        return true;
    }

    private static CompoundTag getRoot(ItemStack stack) {
        CompoundTag tag = getCustomData(stack);
        if (!tag.contains(ROOT)) {
            return null;
        }
        return tag.getCompoundOrEmpty(ROOT);
    }

    private static CompoundTag getCustomData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void setCustomData(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    private static void setRoot(ItemStack stack, CompoundTag root) {
        CompoundTag tag = getCustomData(stack);
        tag.put(ROOT, root);
        setCustomData(stack, tag);
    }
}
