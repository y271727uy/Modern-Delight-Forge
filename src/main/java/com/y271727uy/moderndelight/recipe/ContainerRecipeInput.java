package com.y271727uy.moderndelight.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record ContainerRecipeInput(Container container) implements RecipeInput {
    public ItemStack getItem(int index) {
        return container.getItem(index);
    }

    public int size() {
        return container.getContainerSize();
    }
}
