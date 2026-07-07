package com.andolol.mod.forge;

import com.andolol.mod.item.AndololItemData;
import com.andolol.mod.registry.ModItems;
import com.andolol.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class ForgeMenu extends AbstractContainerMenu {
    private static final int INPUT_SLOT = 0;
    private static final int CATALYST_SLOT = 1;
    private static final int RESULT_SLOT = 2;
    private static final int PLAYER_INVENTORY_START = 3;
    private static final int PLAYER_INVENTORY_END = 30;
    private static final int HOTBAR_START = 30;
    private static final int HOTBAR_END = 39;

    private final Container input = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            ForgeMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public ForgeMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(ModMenus.FORGE, containerId);
        this.pos = pos;
        access = ContainerLevelAccess.create(inventory.player.level(), pos);

        addSlot(new Slot(input, INPUT_SLOT, 26, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !stack.isEmpty();
            }
        });
        addSlot(new Slot(input, CATALYST_SLOT, 54, 42) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isCatalyst(stack);
            }
        });
        addSlot(new Slot(input, RESULT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                ItemStack itemStack = input.getItem(INPUT_SLOT);
                ItemStack catalystStack = input.getItem(CATALYST_SLOT);
                if (!applyForge((ServerPlayer) player, itemStack, catalystStack)) return;
                input.setItem(INPUT_SLOT, ItemStack.EMPTY);
                input.setItem(CATALYST_SLOT, ItemStack.EMPTY);
                input.setChanged();
                super.onTake(player, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 48 + column * 18, 121 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 48 + column * 18, 179));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        updateResult();
    }

    private void updateResult() {
        ItemStack itemStack = input.getItem(INPUT_SLOT);
        ItemStack catalystStack = input.getItem(CATALYST_SLOT);
        ItemStack result = computeResult(itemStack, catalystStack);
        input.setItem(RESULT_SLOT, result);
    }

    private ItemStack computeResult(ItemStack item, ItemStack catalyst) {
        if (item.isEmpty()) return ItemStack.EMPTY;
        if (!AndololItemData.hasProgression(item)) return ItemStack.EMPTY;
        if (catalyst.isEmpty()) return ItemStack.EMPTY;

        if (isElementCrystal(catalyst)) {
            ItemStack result = item.copy();
            int element = elementForCrystal(catalyst);
            AndololItemData.setElement(result, element);
            return result;
        }

        if (isTierMaterial(catalyst)) {
            int currentTier = AndololItemData.getTier(item);
            if (currentTier >= maxTierForMaterial(catalyst)) return ItemStack.EMPTY;
            ItemStack result = item.copy();
            AndololItemData.setTier(result, currentTier + 1);
            return result;
        }

        return ItemStack.EMPTY;
    }

    private boolean applyForge(ServerPlayer player, ItemStack item, ItemStack catalyst) {
        if (item.isEmpty() || catalyst.isEmpty()) return false;
        if (!AndololItemData.hasProgression(item)) return false;

        if (isElementCrystal(catalyst)) {
            int element = elementForCrystal(catalyst);
            int current = AndololItemData.getElement(item);
            if (current == element) return false;
            if (player.experienceLevel < 5 && !player.getAbilities().instabuild) return false;
            if (!player.getAbilities().instabuild) player.giveExperienceLevels(-5);
            AndololItemData.setElement(item, element);
            playApplySound(player);
            return true;
        }

        if (isTierMaterial(catalyst)) {
            int currentTier = AndololItemData.getTier(item);
            if (currentTier >= maxTierForMaterial(catalyst)) return false;
            int cost = (currentTier + 1) * 10;
            if (player.experienceLevel < cost && !player.getAbilities().instabuild) return false;
            if (!player.getAbilities().instabuild) player.giveExperienceLevels(-cost);
            AndololItemData.setTier(item, currentTier + 1);
            int newRarity = AndololItemData.rollRarityUpgrade(AndololItemData.getRarity(item));
            if (newRarity > AndololItemData.getRarity(item)) {
                AndololItemData.setRarity(item, newRarity);
            }
            playApplySound(player);
            return true;
        }

        return false;
    }

    private void playApplySound(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.85F, 0.95F);
    }

    public boolean hasInputItem() {
        return !input.getItem(INPUT_SLOT).isEmpty();
    }

    public boolean hasResult() {
        return !input.getItem(RESULT_SLOT).isEmpty();
    }

    public int getOperationCost() {
        ItemStack item = input.getItem(INPUT_SLOT);
        ItemStack catalyst = input.getItem(CATALYST_SLOT);
        if (item.isEmpty() || catalyst.isEmpty() || !AndololItemData.hasProgression(item)) return 0;
        if (isElementCrystal(catalyst)) return 5;
        if (isTierMaterial(catalyst)) {
            int tier = AndololItemData.getTier(item);
            return (tier + 1) * 10;
        }
        return 0;
    }

    public Component getOperationName() {
        ItemStack catalyst = input.getItem(CATALYST_SLOT);
        if (catalyst.isEmpty()) return Component.empty();
        if (isElementCrystal(catalyst)) return Component.translatable("forge.andolol.apply_element");
        if (isTierMaterial(catalyst)) return Component.translatable("forge.andolol.upgrade_tier");
        return Component.empty();
    }

    public static boolean isCatalyst(ItemStack stack) {
        return isElementCrystal(stack) || isTierMaterial(stack);
    }

    private static boolean isElementCrystal(ItemStack stack) {
        Item item = stack.getItem();
        return item == ModItems.CRYSTAL_IGNIS || item == ModItems.CRYSTAL_GLACIES
                || item == ModItems.CRYSTAL_FULMEN || item == ModItems.CRYSTAL_VENEFICUS;
    }

    private static int elementForCrystal(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ModItems.CRYSTAL_IGNIS) return AndololItemData.ELEMENT_IGNIS;
        if (item == ModItems.CRYSTAL_GLACIES) return AndololItemData.ELEMENT_GLACIES;
        if (item == ModItems.CRYSTAL_FULMEN) return AndololItemData.ELEMENT_FULMEN;
        if (item == ModItems.CRYSTAL_VENEFICUS) return AndololItemData.ELEMENT_VENEFICUS;
        return 0;
    }

    private static boolean isTierMaterial(ItemStack stack) {
        return stack.is(Items.IRON_INGOT) || stack.is(Items.DIAMOND) || stack.is(Items.NETHERITE_INGOT);
    }

    private static int maxTierForMaterial(ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) return 1;
        if (stack.is(Items.DIAMOND)) return 2;
        if (stack.is(Items.NETHERITE_INGOT)) return 3;
        return 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, com.andolol.mod.registry.ModBlocks.FORGE);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, input));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return result;
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index == INPUT_SLOT || index == CATALYST_SLOT) {
            if (!moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, true)) return ItemStack.EMPTY;
        } else if (index == RESULT_SLOT) {
            return ItemStack.EMPTY;
        } else if (isElementCrystal(stack) || isTierMaterial(stack)) {
            if (!moveItemStackTo(stack, CATALYST_SLOT, CATALYST_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
            if (index >= PLAYER_INVENTORY_START && index < PLAYER_INVENTORY_END) {
                if (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) return ItemStack.EMPTY;
            } else if (index >= HOTBAR_START && index < HOTBAR_END && !moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return result;
    }
}
