package com.andolol.mod.item.artifacts;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

public class EternalBowItem extends BowItem {
    public EternalBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getDefaultProjectileRange() {
        return 24;
    }
}
