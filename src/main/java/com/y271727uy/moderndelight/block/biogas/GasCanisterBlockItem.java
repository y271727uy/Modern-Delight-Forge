package com.y271727uy.moderndelight.block.biogas;

import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.List;
import java.util.Optional;
import com.y271727uy.moderndelight.util.TextUtil;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.fml.loading.FMLEnvironment;

public class GasCanisterBlockItem extends BlockItem {
    public GasCanisterBlockItem(Block block) {
        super(block, new Item.Properties().stacksTo(16));
    }

    private static long getFluidAmount(ItemStack stack) {
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getBlockEntityData(stack);
        return nbt != null && nbt.contains("gas_canister.fluid_amount") ? nbt.getLong("gas_canister.fluid_amount") : 0;
    }

    private static FluidVariant getFluidVariant(ItemStack stack) {
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getBlockEntityData(stack);
        if (nbt != null && nbt.contains("gas_canister.fluid_variant", 10)) {
            return FluidVariant.fromNbt(nbt.getCompound("gas_canister.fluid_variant"));
        }
        return FluidVariant.blank();
    }

    public boolean isBarVisible(@Nonnull ItemStack stack) {
        return getFluidAmount(stack) > 0;
    }

    public int getBarWidth(@Nonnull ItemStack stack) {
        long fluidAmount = getFluidAmount(stack);
        return (int) Math.min(13.0f * (float) FluidStack.convertDropletsToMb(fluidAmount) / (float) GasCanisterBlockEntity.getMaxCapacity(), 13);
    }

    public int getBarColor(@Nonnull ItemStack stack) {
        FluidVariant variant = getFluidVariant(stack);
        if (variant.isBlank() || FMLEnvironment.dist != Dist.CLIENT) {
            return 0xFFFFFF;
        }
        return IClientFluidTypeExtensions.of(variant.getFluid()).getTintColor() & 0xFFFFFF;
    }

    public void appendHoverText(@Nonnull ItemStack stack, Item.TooltipContext level, java.util.List<Component> tooltip, @Nonnull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        long amount = getFluidAmount(stack);
        FluidVariant variant = getFluidVariant(stack);
        if (amount > 0 && !variant.isBlank()) {
            tooltip.add(TextUtil.getFluidInfoText(new FluidStack(variant, amount),
                    GasCanisterBlockEntity.getMaxCapacity()));
        }
    }
}
