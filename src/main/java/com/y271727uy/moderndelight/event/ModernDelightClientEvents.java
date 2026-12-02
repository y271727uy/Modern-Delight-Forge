package com.y271727uy.moderndelight.event;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.item.food.SeasoningItem;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, value = Dist.CLIENT)
public final class ModernDelightClientEvents {
    private ModernDelightClientEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        appendFermentQuality(stack, event);
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(stack, "modern_delight_seasoning");
        if (nbt == null) {
            return;
        }

        event.getToolTip().add(Component.translatable(TextUtil.SEASONING_ADDED).withStyle(ChatFormatting.DARK_GRAY));
        for (int i = 1; i <= SeasoningItem.getMaxSeasoning(); i++) {
            if (!nbt.contains("seasoning_" + i)) {
                continue;
            }

            String registerKey = nbt.getString("seasoning_" + i);
            if (registerKey.isEmpty()) {
                continue;
            }

            ResourceLocation id = ResourceLocation.tryParse(registerKey);
            if (id == null) {
                continue;
            }

            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null) {
                event.getToolTip().addAll(TextUtil.generateToolTip(Component.translatable(item.getDescriptionId()), 11184810));
            }
        }
    }

    private static void appendFermentQuality(ItemStack stack, ItemTooltipEvent event) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        if (tag == null || !tag.contains("ferment_quality")) {
            return;
        }
        MutableComponent text = Component.translatable(TextUtil.FERMENTING_QUALITY).withStyle(ChatFormatting.DARK_GRAY);
        text.append(" ");
        switch (tag.getInt("ferment_quality")) {
            case -1 -> text.append(Component.translatable(TextUtil.QUALITY_NEG_1).withStyle(ChatFormatting.DARK_RED));
            case 0 -> text.append(Component.translatable(TextUtil.QUALITY_0).withStyle(ChatFormatting.GOLD));
            case 1 -> text.append(Component.translatable(TextUtil.QUALITY_1).withStyle(ChatFormatting.DARK_GREEN));
            case 2 -> text.append(Component.translatable(TextUtil.QUALITY_2).withStyle(ChatFormatting.GREEN));
            default -> {
                return;
            }
        }
        event.getToolTip().add(text);
    }
}

