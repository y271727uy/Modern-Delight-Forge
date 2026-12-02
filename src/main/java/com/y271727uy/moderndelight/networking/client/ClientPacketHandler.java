package com.y271727uy.moderndelight.networking.client;

import com.y271727uy.moderndelight.block.kitchenware.decor.WoodenPlateBlockEntity;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.block_util.FluidStorageAble;
import com.y271727uy.moderndelight.util.block_util.ItemSyncable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Client-only half of the S2C packets; only loaded through {@code DistExecutor} on the physical client. */
public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    private static BlockEntity getBlockEntity(BlockPos pos) {
        var level = Minecraft.getInstance().level;
        return level == null ? null : level.getBlockEntity(pos);
    }

    public static void syncItems(BlockPos pos, ItemStack[] stacks) {
        if (getBlockEntity(pos) instanceof ItemSyncable inventory) {
            NonNullList<ItemStack> items = inventory.getItems();
            for (int i = 0; i < stacks.length && i < items.size(); i++) {
                items.set(i, stacks[i]);
            }
        }
    }

    public static void syncFluid(BlockPos pos, FluidStack fluid) {
        if (getBlockEntity(pos) instanceof FluidStorageAble storage) {
            storage.setFluid(fluid);
        }
    }

    public static void syncPlateRotation(BlockPos pos, int rotation) {
        if (getBlockEntity(pos) instanceof WoodenPlateBlockEntity plate) {
            plate.setRotate(rotation);
        }
    }
}
