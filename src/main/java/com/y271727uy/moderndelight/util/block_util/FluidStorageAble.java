package com.y271727uy.moderndelight.util.block_util;

import com.y271727uy.moderndelight.networking.packet.FluidSyncS2CPacket;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import com.y271727uy.moderndelight.util.fluid.SingleVariantStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Block entity with a single fluid tank whose content is synced to clients through {@link FluidSyncS2CPacket}. */
public interface FluidStorageAble {
    SingleVariantStorage<FluidVariant> getFluidStorage();

    default void sendFluidPacket(Level level, BlockPos pos) {
        SingleVariantStorage<FluidVariant> storage = getFluidStorage();
        FluidSyncS2CPacket.send(pos, new FluidStack(storage.variant, storage.amount), level);
    }

    /** Client side: applies the synced tank content. */
    default void setFluid(FluidStack fluidStack) {
        SingleVariantStorage<FluidVariant> storage = getFluidStorage();
        storage.variant = fluidStack.getAmount() > 0 ? FluidVariant.of(fluidStack.getFluid()) : FluidVariant.blank();
        storage.amount = fluidStack.getAmount();
    }
}
