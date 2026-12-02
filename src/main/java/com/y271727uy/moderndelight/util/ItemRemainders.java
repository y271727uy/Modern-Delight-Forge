package com.y271727uy.moderndelight.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/** 26.1 replacement for the removed {@code ItemStack#getCraftingRemainingItem()}. */
public final class ItemRemainders {
    private ItemRemainders() {
    }

    /** The item left behind when {@code stack} is used up in crafting (empty when none). */
    public static ItemStack craftingRemainder(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate template = stack.getItem().getCraftingRemainder(stack);
        return template == null ? ItemStack.EMPTY : template.create();
    }
}
