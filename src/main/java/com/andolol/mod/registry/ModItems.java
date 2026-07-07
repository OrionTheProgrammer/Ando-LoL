package com.andolol.mod.registry;

import com.andolol.mod.AndololMod;
import com.andolol.mod.item.artifacts.DawnHammerItem;
import com.andolol.mod.item.artifacts.EternalBowItem;
import com.andolol.mod.item.artifacts.VoidShieldItem;
import com.andolol.mod.item.artifacts.VorpalEdgeItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Item ANDOLOL_ANVIL = register("andolol_anvil",
            new BlockItem(ModBlocks.ANDOLOL_ANVIL, new Item.Properties().setId(key("andolol_anvil"))));
    public static final Item CRYSTAL_IGNIS = register("crystal_ignis",
            new Item(new Item.Properties().setId(key("crystal_ignis"))));
    public static final Item CRYSTAL_GLACIES = register("crystal_glacies",
            new Item(new Item.Properties().setId(key("crystal_glacies"))));
    public static final Item CRYSTAL_FULMEN = register("crystal_fulmen",
            new Item(new Item.Properties().setId(key("crystal_fulmen"))));
    public static final Item CRYSTAL_VENEFICUS = register("crystal_veneficus",
            new Item(new Item.Properties().setId(key("crystal_veneficus"))));
    public static final Item FORGE = register("forge",
            new BlockItem(ModBlocks.FORGE, new Item.Properties().setId(key("forge"))));
    public static final Item VORPAL_EDGE = register("vorpal_edge",
            new VorpalEdgeItem(new Item.Properties().setId(key("vorpal_edge")).durability(1561)));
    public static final Item ETERNAL_BOW = register("eternal_bow",
            new EternalBowItem(new Item.Properties().setId(key("eternal_bow")).durability(768)));
    public static final Item DAWN_HAMMER = register("dawn_hammer",
            new DawnHammerItem(new Item.Properties().setId(key("dawn_hammer")).durability(2031)));
    public static final Item VOID_SHIELD = register("void_shield",
            new VoidShieldItem(new Item.Properties().setId(key("void_shield")).durability(1024)));

    private ModItems() {
    }

    public static void register() {
    }

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, id(name), item);
    }

    private static ResourceKey<Item> key(String name) {
        return ResourceKey.create(Registries.ITEM, id(name));
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, name);
    }
}
