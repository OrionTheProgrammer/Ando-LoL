package com.andolol.mod;

import com.andolol.mod.item.AndololItemEvents;
import com.andolol.mod.network.ModNetworking;
import com.andolol.mod.registry.ModBlocks;
import com.andolol.mod.registry.ModItems;
import com.andolol.mod.registry.ModMenus;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;

public class AndololMod implements ModInitializer {
    public static final String MOD_ID = "andolol";

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModMenus.register();
        ModNetworking.registerServerbound();
        AndololItemEvents.register();
        addCreativeTabContents();
    }

    private void addCreativeTabContents() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> {
                    output.accept(ModItems.ANDOLOL_ANVIL);
                    output.accept(ModItems.FORGE);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(output -> {
                    output.accept(ModItems.CRYSTAL_IGNIS);
                    output.accept(ModItems.CRYSTAL_GLACIES);
                    output.accept(ModItems.CRYSTAL_FULMEN);
                    output.accept(ModItems.CRYSTAL_VENEFICUS);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(output -> {
                    output.accept(ModItems.VORPAL_EDGE);
                    output.accept(ModItems.ETERNAL_BOW);
                    output.accept(ModItems.DAWN_HAMMER);
                    output.accept(ModItems.VOID_SHIELD);
                });
    }
}
