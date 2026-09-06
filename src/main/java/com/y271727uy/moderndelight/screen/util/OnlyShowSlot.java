package com.y271727uy.moderndelight.screen.util;

import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class OnlyShowSlot extends SlotItemHandler {
    public OnlyShowSlot(IItemHandler inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    public boolean mayPickup(Player player) {
        return false;
    }
}
