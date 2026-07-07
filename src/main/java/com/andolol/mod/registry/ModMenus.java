package com.andolol.mod.registry;

import com.andolol.mod.AndololMod;
import com.andolol.mod.forge.ForgeMenu;
import com.andolol.mod.menu.AndololAnvilMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final MenuType<AndololAnvilMenu> ANDOLOL_ANVIL = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "andolol_anvil"),
            new ExtendedMenuType<>(AndololAnvilMenu::new, BlockPos.STREAM_CODEC)
    );
    public static final MenuType<ForgeMenu> FORGE = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "forge"),
            new ExtendedMenuType<>(ForgeMenu::new, BlockPos.STREAM_CODEC)
    );

    private ModMenus() {
    }

    public static void register() {
    }
}
