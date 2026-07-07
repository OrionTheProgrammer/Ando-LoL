package com.andolol.mod.client;

import com.andolol.mod.item.AndololItemEvents;
import com.andolol.mod.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screens.MenuScreens;

public final class AndololClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.ANDOLOL_ANVIL, AndololAnvilScreen::new);
        MenuScreens.register(ModMenus.FORGE, ForgeScreen::new);
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> AndololItemEvents.appendTooltip(stack, lines));
    }
}
