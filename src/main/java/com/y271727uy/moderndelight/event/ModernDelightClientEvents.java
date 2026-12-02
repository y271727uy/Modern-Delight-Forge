package com.y271727uy.moderndelight.event;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.item.food.SeasoningItem;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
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
        appendBlockTooltip(stack, event);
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

            String registerKey = nbt.getStringOr("seasoning_" + i, "");
            if (registerKey.isEmpty()) {
                continue;
            }

            Identifier id = Identifier.tryParse(registerKey);
            if (id == null) {
                continue;
            }

            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null) {
                event.getToolTip().addAll(TextUtil.generateToolTip(Component.translatable(item.getDescriptionId()), 11184810));
            }
        }
    }

    /** Lines of blocks implementing {@link com.y271727uy.moderndelight.util.block_util.BlockTooltipProvider}, right below the name. */
    private static void appendBlockTooltip(ItemStack stack, ItemTooltipEvent event) {
        if (!(stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem)
                || !(blockItem.getBlock() instanceof com.y271727uy.moderndelight.util.block_util.BlockTooltipProvider provider)) {
            return;
        }
        java.util.List<Component> lines = new java.util.ArrayList<>();
        provider.appendHoverText(stack, event.getContext(), net.minecraft.world.item.component.TooltipDisplay.DEFAULT, lines::add, event.getFlags());
        java.util.List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }

    private static void appendFermentQuality(ItemStack stack, ItemTooltipEvent event) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        if (tag == null || !tag.contains("ferment_quality")) {
            return;
        }
        MutableComponent text = Component.translatable(TextUtil.FERMENTING_QUALITY).withStyle(ChatFormatting.DARK_GRAY);
        text.append(" ");
        switch (tag.getIntOr("ferment_quality", 0)) {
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

