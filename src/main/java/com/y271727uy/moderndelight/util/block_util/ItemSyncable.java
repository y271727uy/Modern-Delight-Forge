package com.y271727uy.moderndelight.util.block_util;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/** Block entity whose item list is mirrored to clients by {@code ItemStackSyncS2CPacket}. */
public interface ItemSyncable {
    /** Must return the same instance every time it's called. */
    NonNullList<ItemStack> getItems();
}
