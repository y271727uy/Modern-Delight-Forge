package com.y271727uy.moderndelight.item.tools;


import net.minecraft.core.registries.Registries;import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import com.y271727uy.moderndelight.util.fluid.FluidConstants;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.fml.loading.FMLEnvironment;
import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class FermentationTankItem extends Item {
    public static final long CAPACITY = 5 * FluidConstants.BUCKET;

    public FermentationTankItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        setFluidStack(stack, new FluidStack(FluidVariant.blank(), 0));
        resetBacteria(stack);
        super.onCraftedBy(stack, level, player);
    }

    private static boolean isTank(ItemStack stack) {
        return stack.is(ModItems.FERMENTATION_TANK.get());
    }

    public static FluidStack getFluidStack(ItemStack stack) {
        if (isTank(stack)) {
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
            if (nbt != null && nbt.contains("fermentation_fluid") && nbt.contains("fermentation_fluid_amount")) {
                return new FluidStack(
                        FluidVariant.of(FluidStack.getFluidFromString(nbt.getString("fermentation_fluid"))),
                        nbt.getLong("fermentation_fluid_amount"));
            }
        }
        return new FluidStack(FluidVariant.blank(), 0);
    }

    public static long getFluidAmount(ItemStack stack) {
        if (isTank(stack)) {
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
            if (nbt != null && nbt.contains("fermentation_fluid_amount")) {
                return nbt.getLong("fermentation_fluid_amount");
            }
        }
        return 0;
    }

    public static void setFluidStack(ItemStack stack, FluidStack fluidStack) {
        if (isTank(stack)) {
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(stack);
            nbt.putString("fermentation_fluid", BuiltInRegistries.FLUID.getKey(fluidStack.getFluid()).toString());
            com.y271727uy.moderndelight.util.ItemNbt.set(stack, nbt);
            nbt.putLong("fermentation_fluid_amount", fluidStack.getAmount());
            com.y271727uy.moderndelight.util.ItemNbt.set(stack, nbt);
        }
    }

    @Nullable
    public static Map<BacteriaType, Integer> getBacteriaMap(ItemStack stack) {
        if (isTank(stack)) {
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
            if (nbt != null && nbt.contains("bacteria_cfu")) {
                int[] cfu = nbt.getIntArray("bacteria_cfu");
                Map<BacteriaType, Integer> map = new EnumMap<>(BacteriaType.class);
                for (int i = 0; i < BacteriaType.values().length; i++) {
                    BacteriaType b = BacteriaType.getBacteriaFromRawID(i);
                    map.put(b, i < cfu.length ? cfu[i] : 0);
                }
                return map;
            }
        }
        return null;
    }

    public static void setBacteria(ItemStack stack, int[] bacteriaCFU) {
        if (isTank(stack)) {
            com.y271727uy.moderndelight.util.ItemNbt.update(stack, t -> t.putIntArray("bacteria_cfu", bacteriaCFU));
        }
    }

    public static void setBacteria(ItemStack stack, BacteriaType bacteriaType, int cfu) {
        if (!isTank(stack)) {
            return;
        }
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(stack);
        int size = BacteriaType.values().length;
        int[] cfus = new int[size];
        if (nbt.contains("bacteria_cfu")) {
            int[] old = nbt.getIntArray("bacteria_cfu");
            System.arraycopy(old, 0, cfus, 0, Math.min(old.length, size));
        }
        cfus[bacteriaType.getRawID()] = cfu;
        nbt.putIntArray("bacteria_cfu", cfus);
        com.y271727uy.moderndelight.util.ItemNbt.set(stack, nbt);
    }

    public static void resetBacteria(ItemStack stack) {
        if (isTank(stack)) {
            com.y271727uy.moderndelight.util.ItemNbt.update(stack, t -> t.putIntArray("bacteria_cfu", new int[BacteriaType.values().length]));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> tooltip, TooltipFlag context) {
        if (Screen.hasShiftDown()) {
            tooltip.add(TextUtil.getShiftText(true));
            tooltip.add(TextUtil.getCtrlText(false));
            tooltip.add(Component.literal(" "));
            tooltip.addAll(TextUtil.generateToolTip(Component.translatable(TextUtil.FERMENTATION_TANK)));
        } else if (Screen.hasControlDown()) {
            tooltip.add(TextUtil.getShiftText(false));
            tooltip.add(TextUtil.getCtrlText(true));
            tooltip.add(Component.literal(" "));
            FluidStack fluidStack = getFluidStack(stack);
            tooltip.add(TextUtil.getFluidInfoText(fluidStack, (int) FluidStack.convertDropletsToMb(CAPACITY)));
            Map<BacteriaType, Integer> bacteria = getBacteriaMap(stack);
            if (bacteria != null) {
                for (Map.Entry<BacteriaType, Integer> entry : bacteria.entrySet()) {
                    MutableComponent text = Component.translatable(entry.getKey().getTranslationKey()).withStyle(ChatFormatting.DARK_GRAY);
                    text.append(Component.literal(": ").withStyle(ChatFormatting.DARK_GRAY));
                    text.append(Component.literal(entry.getValue() + " CFU").withStyle(ChatFormatting.GRAY));
                    tooltip.add(text);
                }
            }
        } else {
            tooltip.add(TextUtil.getShiftText(false));
            tooltip.add(TextUtil.getCtrlText(false));
        }
        super.appendHoverText(stack, level, tooltip, context);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        long amount = Math.min(getFluidAmount(stack), CAPACITY);
        if (amount <= 0) {
            return 0;
        }
        return Math.max(1, (int) Math.round(13.0 * amount / CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        FluidVariant fluidVariant = getFluidStack(stack).getFluidVariant();
        if (fluidVariant.isBlank() || FMLEnvironment.dist != Dist.CLIENT) {
            return 0xFFFFFF;
        }
        return IClientFluidTypeExtensions.of(fluidVariant.getFluid()).getTintColor() & 0xFFFFFF;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getFluidAmount(stack) > 0;
    }
}
