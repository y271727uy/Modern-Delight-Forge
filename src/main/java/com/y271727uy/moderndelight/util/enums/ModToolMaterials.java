package com.y271727uy.moderndelight.util.enums;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;

public final class ModToolMaterials {
    private ModToolMaterials() {
    }

    public static final ToolMaterial STRING = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 3.0f, 1.0f, 3, ItemTags.WOODEN_TOOL_MATERIALS);
    public static final ToolMaterial STONE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 80, 4.0f, 1.0f, 12, ItemTags.STONE_TOOL_MATERIALS);
    public static final ToolMaterial COPPER = new ToolMaterial(
            BlockTags.INCORRECT_FOR_COPPER_TOOL, 171, 5.0f, 1.5f, 5, ItemTags.COPPER_TOOL_MATERIALS);
    public static final ToolMaterial AMETHYST = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 720, 7.0f, 2.0f, 10, ItemTags.DIAMOND_TOOL_MATERIALS);
}
