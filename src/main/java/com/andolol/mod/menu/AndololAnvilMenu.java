package com.andolol.mod.menu;

import com.andolol.mod.item.AndololAnvilCosts;
import com.andolol.mod.item.AndololItemData;
import com.andolol.mod.registry.ModBlocks;
import com.andolol.mod.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AndololAnvilMenu extends AbstractContainerMenu {
    private static final int INPUT_SLOT = 0;
    private static final int MAGIC_INK_SLOT = 1;
    private static final int PLAYER_INVENTORY_START = 2;
    private static final int PLAYER_INVENTORY_END = 29;
    private static final int HOTBAR_START = 29;
    private static final int HOTBAR_END = 38;

    private final Container input = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            AndololAnvilMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public AndololAnvilMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(ModMenus.ANDOLOL_ANVIL, containerId);
        this.pos = pos;
        access = ContainerLevelAccess.create(inventory.player.level(), pos);

        addSlot(new Slot(input, INPUT_SLOT, 26, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !stack.isEmpty();
            }
        });
        addSlot(new Slot(input, MAGIC_INK_SLOT, 54, 42) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GLOW_INK_SAC);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 48 + column * 18, 139 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 48 + column * 18, 197));
        }
    }

    public boolean applyCustomization(ServerPlayer player, String name, String lore, String frames, int intervalTicks, boolean clear) {
        if (!stillValid(player)) {
            return false;
        }

        ItemStack stack = input.getItem(INPUT_SLOT);
        if (stack.isEmpty()) {
            return false;
        }
        if (clear && !AndololItemData.hasCustomization(stack)) {
            return false;
        }

        AndololAnvilCosts costs = clear
                ? AndololAnvilCosts.forClear()
                : AndololAnvilCosts.forApply(name, lore, frames);
        if (!costs.hasChanges()) {
            return false;
        }
        if (!canPay(player, costs)) {
            player.sendOverlayMessage(Component.translatable("message.andolol.anvil.cost_missing", costs.ink(), costs.levels()));
            return false;
        }

        pay(player, costs);

        if (clear) {
            AndololItemData.clearCustomization(stack);
        } else {
            AndololItemData.applyCustomization(stack, name, lore, frames, intervalTicks);
        }
        playApplyFeedback(player, stack, clear);
        broadcastChanges();
        return true;
    }

    public boolean hasInputItem() {
        return !input.getItem(INPUT_SLOT).isEmpty();
    }

    public int getMagicInkCount() {
        return input.getItem(MAGIC_INK_SLOT).getCount();
    }

    public boolean hasCustomizations() {
        return AndololItemData.hasCustomization(input.getItem(INPUT_SLOT));
    }

    private boolean canPay(ServerPlayer player, AndololAnvilCosts costs) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        return input.getItem(MAGIC_INK_SLOT).getCount() >= costs.ink() && player.experienceLevel >= costs.levels();
    }

    private void pay(ServerPlayer player, AndololAnvilCosts costs) {
        if (player.getAbilities().instabuild) {
            return;
        }
        if (costs.ink() > 0) {
            input.removeItem(MAGIC_INK_SLOT, costs.ink());
        }
        if (costs.levels() > 0) {
        player.giveExperienceLevels(-costs.levels());
        }
        input.setChanged();
    }

    private void playApplyFeedback(ServerPlayer player, ItemStack stack, boolean clear) {
        player.sendOverlayMessage(Component.translatable(clear ? "message.andolol.anvil.cleared" : "message.andolol.anvil.applied", stack.getHoverName()));
        access.execute((level, blockPos) -> {
            level.playSound(null, pos, clear ? SoundEvents.GRINDSTONE_USE : SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.85F, clear ? 1.15F : 0.95F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        clear ? ParticleTypes.POOF : ParticleTypes.ENCHANT,
                        pos.getX() + 0.5D,
                        pos.getY() + 1.1D,
                        pos.getZ() + 0.5D,
                        clear ? 8 : 16,
                        0.25D,
                        0.15D,
                        0.25D,
                        clear ? 0.02D : 0.06D
                );
            }
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ANDOLOL_ANVIL);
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
        if (slot == null || !slot.hasItem()) {
            return result;
        }

        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index == INPUT_SLOT || index == MAGIC_INK_SLOT) {
            if (!moveItemStackTo(stack, PLAYER_INVENTORY_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.GLOW_INK_SAC)) {
            if (!moveItemStackTo(stack, MAGIC_INK_SLOT, MAGIC_INK_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
            if (index >= PLAYER_INVENTORY_START && index < PLAYER_INVENTORY_END) {
                if (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= HOTBAR_START && index < HOTBAR_END && !moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return result;
    }
}
