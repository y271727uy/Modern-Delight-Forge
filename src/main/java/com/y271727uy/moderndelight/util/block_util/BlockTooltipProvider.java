package com.y271727uy.moderndelight.util.block_util;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Blocks lost {@code appendHoverText} in 26.1. Blocks implementing this keep their item tooltip: the client
 * tooltip event adds these lines for the block's item.
 */
public interface BlockTooltipProvider {
    void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag);
}
