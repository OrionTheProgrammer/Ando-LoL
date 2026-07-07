package com.andolol.mod.registry;

import com.andolol.mod.AndololMod;
import com.andolol.mod.block.AndololAnvilBlock;
import com.andolol.mod.forge.ForgeBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block ANDOLOL_ANVIL = register("andolol_anvil",
            new AndololAnvilBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL)
                    .setId(key("andolol_anvil"))
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.ANVIL)));
    public static final Block FORGE = register("forge",
            new ForgeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMITHING_TABLE)
                    .setId(key("forge"))
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.ANVIL)));

    private ModBlocks() {
    }

    public static void register() {
    }

    private static Block register(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, id(name), block);
    }

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, id(name));
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, name);
    }
}
