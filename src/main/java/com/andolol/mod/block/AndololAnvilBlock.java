package com.andolol.mod.block;

import com.andolol.mod.menu.AndololAnvilMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AndololAnvilBlock extends AnvilBlock {
    private static final Component TITLE = Component.translatable("container.andolol.andolol_anvil");

    public AndololAnvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new ExtendedMenuProvider<BlockPos>() {
                @Override
                public BlockPos getScreenOpeningData(ServerPlayer player) {
                    return pos;
                }

                @Override
                public Component getDisplayName() {
                    return TITLE;
                }

                @Override
                public AndololAnvilMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, Player owner) {
                    return new AndololAnvilMenu(containerId, inventory, pos);
                }
            });
        }

        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}
