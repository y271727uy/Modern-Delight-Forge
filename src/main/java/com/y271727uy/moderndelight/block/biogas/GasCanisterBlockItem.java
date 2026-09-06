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

public class GasCanisterBlockItem extends BlockItem {
    public GasCanisterBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16));
    }

    public boolean isBarVisible(@Nonnull ItemStack stack) {
        return true;
    }

    public int getBarWidth(@Nonnull ItemStack stack) {
        CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTagWithoutId()).orElse(null);
        if (nbtCompound != null && nbtCompound.contains("gas_canister.fluid_amount")) {
            long fluidAmount = nbtCompound.getLongOr("gas_canister.fluid_amount", 0L);
            return (int) Math.min(13.0f * (float) FluidStack.convertDropletsToMb(fluidAmount) / (float) GasCanisterBlockEntity.getMaxCapacity(), 13);
        }
        return 0;
    }

    public int getBarColor(@Nonnull ItemStack stack) {
        CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTagWithoutId()).orElse(null);
        if (nbtCompound != null && nbtCompound.contains("gas_canister.fluid_amount")) {
            long fluidAmount = nbtCompound.getLongOr("gas_canister.fluid_amount", 0L);
            float f = (float) FluidStack.convertDropletsToMb(fluidAmount) / (float) GasCanisterBlockEntity.getMaxCapacity();
            return 0x00FF00;
        }
        return 0x00ff00;
    }

    public void appendHoverText(@Nonnull ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, @Nonnull TooltipFlag flag) {
        super.appendHoverText(stack, level, display, tooltip, flag);
        CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTagWithoutId()).orElse(null);
        if (nbtCompound != null && nbtCompound.contains("gas_canister.fluid_amount")) {
            long mb = FluidStack.convertDropletsToMb(nbtCompound.getLongOr("gas_canister.fluid_amount", 0L));
            Component fluidName = getFluidName(nbtCompound);
            tooltip.accept(Component.literal("Fluid: ").append(fluidName.copy().withStyle(net.minecraft.ChatFormatting.GRAY))
                    .append(Component.literal(" ").withStyle(net.minecraft.ChatFormatting.GRAY))
                    .append(Component.literal(String.valueOf(mb)).withStyle(net.minecraft.ChatFormatting.GRAY))
                    .append(Component.literal("mB").withStyle(net.minecraft.ChatFormatting.GRAY)));
        }
    }

    private static Component getFluidName(CompoundTag nbtCompound) {
        if (nbtCompound.contains("gas_canister.fluid_variant")) {
            FluidVariant variant = FluidVariant.fromNbt(nbtCompound.getCompoundOrEmpty("gas_canister.fluid_variant"));
            if (!variant.isBlank()) {
                return Component.translatable(variant.getFluid().getFluidType().getDescriptionId());
            }
        }
        return Component.translatable("block.minecraft.air");
    }
}
