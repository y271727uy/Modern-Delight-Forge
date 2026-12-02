package com.y271727uy.moderndelight.block.biogas;

import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.ItemNbt;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class GasCanisterBlockItem extends BlockItem {
    public GasCanisterBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16));
    }

    private static long getFluidAmount(ItemStack stack) {
        CompoundTag nbt = ItemNbt.getBlockEntityData(stack);
        return nbt != null ? nbt.getLongOr("gas_canister.fluid_amount", 0L) : 0L;
    }

    private static FluidVariant getFluidVariant(ItemStack stack) {
        CompoundTag nbt = ItemNbt.getBlockEntityData(stack);
        if (nbt != null && nbt.contains("gas_canister.fluid_variant")) {
            return FluidVariant.fromNbt(nbt.getCompoundOrEmpty("gas_canister.fluid_variant"));
        }
        return FluidVariant.blank();
    }

    @Override
    public boolean isBarVisible(@Nonnull ItemStack stack) {
        return getFluidAmount(stack) > 0;
    }

    @Override
    public int getBarWidth(@Nonnull ItemStack stack) {
        long fluidAmount = getFluidAmount(stack);
        return (int) Math.min(13.0f * (float) FluidStack.convertDropletsToMb(fluidAmount) / (float) GasCanisterBlockEntity.getMaxCapacity(), 13);
    }

    @Override
    public int getBarColor(@Nonnull ItemStack stack) {
        FluidVariant variant = getFluidVariant(stack);
        if (variant.isBlank() || FMLEnvironment.getDist() != Dist.CLIENT) {
            return 0xFFFFFF;
        }
        return com.y271727uy.moderndelight.screen.util.FluidStackRenderer.tint(new net.neoforged.neoforge.fluids.FluidStack(variant.getFluid(), 1000)) & 0xFFFFFF;
    }

    @Override
    public void appendHoverText(@Nonnull ItemStack stack, Item.TooltipContext level, TooltipDisplay display, Consumer<Component> tooltip, @Nonnull TooltipFlag flag) {
        super.appendHoverText(stack, level, display, tooltip, flag);
        long amount = getFluidAmount(stack);
        FluidVariant variant = getFluidVariant(stack);
        if (amount > 0 && !variant.isBlank()) {
            tooltip.accept(TextUtil.getFluidInfoText(new FluidStack(variant, amount),
                    GasCanisterBlockEntity.getMaxCapacity()));
        }
    }
}
