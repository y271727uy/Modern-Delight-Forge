package com.y271727uy.moderndelight.block.power.batteries;
import net.neoforged.neoforge.energy.IEnergyStorage;

import com.y271727uy.moderndelight.util.energy.StackEnergyStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;

public class BatteryBlockItem extends BlockItem {
    final AbstractBatteryBlock batteryBlock;
    
    public BatteryBlockItem(AbstractBatteryBlock block) {
        super(block, new Item.Properties().stacksTo(1));
        this.batteryBlock = block;
    }
    
    public static final String TOOLTIP_TEXT = "toolTipText.moderndelight.battery_name";
    
    public void appendHoverText(ItemStack stack, Item.TooltipContext world, java.util.List<Component> tooltip, TooltipFlag options) {
        CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTag()).orElse(null);
        if (nbtCompound != null) {
            if (nbtCompound.contains(AbstractBatteryBlock.BATTERY_POWER_TAG)) {
                int energy = AbstractBatteryBlock.getBatteryEnergy(stack);
                int maxEnergy = AbstractBatteryBlock.getBatteryMaxEnergy(stack);
                tooltip.add(Component.translatable(TOOLTIP_TEXT).withStyle(ChatFormatting.DARK_GRAY));
                tooltip.add(Component.literal(energy + "/" + maxEnergy + " FE").withStyle(ChatFormatting.GRAY));
            }
        }
        super.appendHoverText(stack, world, tooltip, options);
    }

    public int getBarWidth(ItemStack stack) {
        int maxEnergy = AbstractBatteryBlock.getBatteryMaxEnergy(stack);
        if (maxEnergy > 0) {
            return (int) Math.min(1 + 12L * AbstractBatteryBlock.getBatteryEnergy(stack) / maxEnergy, 13);
        }
        return 0;
    }

    public int getBarColor(ItemStack stack) {
        return 0xffffff;
    }

    public boolean isBarVisible(ItemStack stack) {
        return true;
    }


    /** Registered as the item energy capability in {@code ModCapabilities}. */
    public static IEnergyStorage createEnergyStorage(ItemStack stack) {
        int capacity = AbstractBatteryBlock.getBatteryMaxEnergy(stack);
        return new StackEnergyStorage(stack, capacity, capacity, capacity) {
            @Override
            protected int readEnergy() {
                return AbstractBatteryBlock.getBatteryEnergy(stack);
            }

            @Override
            protected void writeEnergy(int energy) {
                AbstractBatteryBlock.setBatteryEnergy(stack, energy);
            }
        };
    }
}
