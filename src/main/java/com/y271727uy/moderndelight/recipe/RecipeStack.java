package com.y271727uy.moderndelight.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * A recipe output that becomes an {@link ItemStack} only when first used. Since 26.1 item components are bound
 * after recipes are parsed, so a recipe codec must not create stacks while decoding.
 */
public final class RecipeStack {
    public static final RecipeStack EMPTY = new RecipeStack(null, 0);

    @Nullable
    private final Item item;
    private final int count;
    @Nullable
    private ItemStack stack;

    private RecipeStack(@Nullable Item item, int count) {
        this.item = item;
        this.count = count;
    }

    public static RecipeStack of(Item item, int count) {
        return new RecipeStack(item, count);
    }

    /** Wraps a stack decoded from the network, where components are already bound. */
    public static RecipeStack of(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        RecipeStack result = new RecipeStack(stack.getItem(), stack.getCount());
        result.stack = stack.copy();
        return result;
    }

    /** The output stack; callers that hand it out or change it must {@link ItemStack#copy() copy} it. */
    public ItemStack get() {
        if (stack == null) {
            stack = item == null ? ItemStack.EMPTY : new ItemStack(item, count);
        }
        return stack;
    }

    public boolean isEmpty() {
        return item == null || count <= 0;
    }
}
