package com.y271727uy.moderndelight.util;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class RegistryIds {
    private static final ThreadLocal<ResourceKey<net.minecraft.world.level.block.Block>> BLOCK = new ThreadLocal<>();
    private static final ThreadLocal<ResourceKey<Item>> ITEM = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BLOCK_ITEM = new ThreadLocal<>();

    private RegistryIds() {
    }

    public static void pushBlock(String name) {
        BLOCK.set(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, name)));
    }

    public static void popBlock() {
        BLOCK.remove();
    }

    public static void pushItem(String name) {
        ITEM.set(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, name)));
    }

    /**
     * Like {@link #pushItem}, for the item of the block with the same name: it is named by the block's translation
     * key, as every BlockItem was before 1.21.2 ({@code block.moderndelight.<name>}).
     */
    public static void pushBlockItem(String name) {
        pushItem(name);
        BLOCK_ITEM.set(Boolean.TRUE);
    }

    public static void popItem() {
        ITEM.remove();
        BLOCK_ITEM.remove();
    }

    public static BlockBehaviour.Properties applyBlock(BlockBehaviour.Properties properties) {
        ResourceKey<net.minecraft.world.level.block.Block> key = BLOCK.get();
        if (key != null) {
            properties.setId(key);
        }
        return properties;
    }

    public static Item.Properties itemProps() {
        Item.Properties properties = new Item.Properties();
        ResourceKey<Item> key = ITEM.get();
        if (key != null) {
            properties.setId(key);
            if (BLOCK_ITEM.get() != null) {
                properties.useBlockDescriptionPrefix();
            }
        }
        return properties;
    }
}
