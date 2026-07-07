package com.andolol.mod.mixin;

import com.andolol.mod.item.AndololItemData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Unique
    private void andolol$tryTierUpgrade() {
        SmithingMenu menu = (SmithingMenu)(Object)this;
        var slots = menu.slots;
        if (slots.size() < 4) return;

        ItemStack base = slots.get(1).getItem();
        ItemStack addition = slots.get(2).getItem();
        ItemStack currentResult = slots.get(3).getItem();

        if (base.isEmpty() || addition.isEmpty() || !currentResult.isEmpty()) return;
        if (!AndololItemData.hasProgression(base)) return;

        ItemStack result = andolol$upgradeTier(base, addition);
        if (result.isEmpty()) return;

        slots.get(3).set(result);
    }

    @Unique
    private ItemStack andolol$upgradeTier(ItemStack base, ItemStack addition) {
        Identifier baseId = BuiltInRegistries.ITEM.getKey(base.getItem());
        if (baseId == null) return ItemStack.EMPTY;

        String path = baseId.getPath();
        String newPath = null;

        if (addition.is(Items.DIAMOND)) {
            if (path.startsWith("iron_")) newPath = "diamond_" + path.substring(5);
            else if (path.startsWith("golden_")) newPath = "diamond_" + path.substring(7);
            else if (path.startsWith("stone_")) newPath = "iron_" + path.substring(6);
        } else if (addition.is(Items.NETHERITE_INGOT)) {
            if (path.startsWith("diamond_")) newPath = "netherite_" + path.substring(8);
            else if (path.startsWith("golden_")) newPath = "netherite_" + path.substring(7);
        } else if (addition.is(Items.IRON_INGOT)) {
            if (path.startsWith("stone_")) newPath = "iron_" + path.substring(6);
            else if (path.startsWith("wooden_")) newPath = "stone_" + path.substring(7);
        }

        if (newPath == null || newPath.equals(path)) return ItemStack.EMPTY;

        Identifier resultId = Identifier.fromNamespaceAndPath(baseId.getNamespace(), newPath);
        var item = BuiltInRegistries.ITEM.getValue(resultId);
        if (item == null || item == Items.AIR) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(item);
        var data = base.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            result.set(DataComponents.CUSTOM_DATA, data);
            int currentTier = AndololItemData.getTier(result);
            AndololItemData.setTier(result, currentTier + 1);
            int currentRarity = AndololItemData.getRarity(result);
            int newRarity = AndololItemData.rollRarityUpgrade(currentRarity);
            if (newRarity > currentRarity) {
                AndololItemData.setRarity(result, newRarity);
            }
        }

        return result;
    }

    @Inject(method = "slotsChanged", at = @At("HEAD"))
    private void andolol$onSlotsChanged(Container container, CallbackInfo ci) {
        andolol$tryTierUpgrade();
    }
}
