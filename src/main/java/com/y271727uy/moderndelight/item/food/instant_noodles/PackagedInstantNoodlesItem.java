package com.y271727uy.moderndelight.item.food.instant_noodles;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.SpecialIngredient;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.SimpleContainer;

public class PackagedInstantNoodlesItem extends Item {
    public PackagedInstantNoodlesItem() {
        super(com.y271727uy.moderndelight.util.RegistryIds.itemProps());
    }

    public static SpecialIngredient getSpecialIngredient(ItemStack stack) {
        List<Item> items = getStacksFromNbt(stack);
        if (items == null) {
            return null;
        }

        SimpleContainer inventory = new SimpleContainer(items.size());
        for (int i = 0; i < items.size(); i++) {
            inventory.setItem(i, new ItemStack(items.get(i)));
        }
        for (SpecialIngredient ingredient : SpecialIngredient.values()) {
            if (ingredient.match(inventory)) {
                return ingredient;
            }
        }
        return null;
    }

    public String getDescriptionId(ItemStack stack) {
        SpecialIngredient special = getSpecialIngredient(stack);
        if (special != null) {
            return special.toTranslationKey();
        }
        if (isUnhealthy(stack)) {
            return TextUtil.NOODLE_UNHEALTHY;
        }
        return super.getDescriptionId();
    }

    public static boolean isUnhealthy(ItemStack noodleItem) {
        if (getSpecialIngredient(noodleItem) != null) {
            return false;
        }
        List<Item> items = getStacksFromNbt(noodleItem);
        if (items != null) {
            for (Item item : items) {
                if (!new net.minecraft.world.item.ItemStack(item).has(net.minecraft.core.component.DataComponents.FOOD)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        setToolTipFromNoodles(stack, tooltip);
        super.appendHoverText(stack, level, display, tooltip, flag);
    }

    public static void setToolTipFromNoodles(ItemStack noodles, java.util.function.Consumer<Component> tooltip) {
        List<Item> items = getStacksFromNbt(noodles);
        if (items != null) {
            tooltip.accept(Component.translatable(TextUtil.INGREDIENTS).withStyle(ChatFormatting.DARK_GRAY));
            for (Item item : items) {
                if (item != Items.AIR) {
                    tooltip.accept(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 32;
    }

    public static List<Item> getStacksFromNbt(ItemStack stack) {
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.get(stack) == null ? null : com.y271727uy.moderndelight.util.ItemNbt.get(stack).getCompoundOrEmpty("instant_noodles_ingredients");
        if (nbt != null) {
            List<Item> itemStacks = new ArrayList<>();
            for (int i = 1; i <= 7; i++) {
                String key = "ingredients_" + i;
                if (!nbt.contains(key)) {
                    continue;
                }
                String registerKey = nbt.getStringOr(key, "");
                Identifier id = Identifier.tryParse(registerKey);
                if (id == null) {
                    continue;
                }
                Item item = BuiltInRegistries.ITEM.getValue(id);
                if (item != Items.AIR) {
                    itemStacks.add(item);
                }
            }
            if (!itemStacks.isEmpty()) {
                return itemStacks;
            }
        }
        return null;
    }

}
