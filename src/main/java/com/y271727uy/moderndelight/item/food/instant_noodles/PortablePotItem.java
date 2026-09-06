package com.y271727uy.moderndelight.item.food.instant_noodles;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.tag.TagKeys;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

public class PortablePotItem extends net.minecraft.world.item.Item {
    public PortablePotItem() {
        super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getMainHandItem();
        BlockHitResult hit = net.minecraft.world.item.Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return new InteractionResultHolder<>(InteractionResult.PASS, player.getItemInHand(hand));
        }

        BlockPos pos = hit.getBlockPos();
        if (!level.getFluidState(pos).is(FluidTags.WATER)) {
            return new InteractionResultHolder<>(InteractionResult.PASS, player.getItemInHand(hand));
        }

        if (hasWater(stack)) {
            return new InteractionResultHolder<>(InteractionResult.PASS, player.getItemInHand(hand));
        }

        if (level.isClientSide) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, player.getItemInHand(hand));
        }

        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(stack);
        tag.putBoolean("has_water", true);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BOTTLE_FILL, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 0.8F + level.getRandom().nextFloat() * 0.4F);

        if (hasNoodle(stack) && hasQuicklime(stack)) {
            ItemStack cooked = new ItemStack(ModItems.COOKED_PORTABLE_POT.get());
            CompoundTag cookedTag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(cooked);
            cookedTag.put("noodles_data", getOrCreateNoodlesData(tag));
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.DIRTY_WRAPPING_PAPER.get()));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, cooked);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, player.getItemInHand(hand));
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, player.getItemInHand(hand));
    }

    public boolean overrideOtherStackedOnMe(ItemStack pot, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.mayPickup(player)) {
            return false;
        }

        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(pot);
        if (other.getItem() instanceof PackagedInstantNoodlesItem) {
            if (hasNoodle(pot)) {
                return false;
            }
            tag.put("noodles_data", saveSingleItem(other));
            other.shrink(1);
            playInsertSound(player);
            cookInSlotIfReady(pot, slot, player);
            return true;
        } else if (isQuicklime(other.getItem())) {
            if (hasQuicklime(pot)) {
                return false;
            }
            tag.putBoolean("has_quicklime", true);
            other.shrink(1);
            playInsertSound(player);
            cookInSlotIfReady(pot, slot, player);
            return true;
        } else if (other.is(Items.WATER_BUCKET)) {
            if (hasWater(pot)) {
                return false;
            }
            tag.putBoolean("has_water", true);
            other.shrink(1);
            access.set(new ItemStack(Items.BUCKET));
            playWaterFillSound(player);
            cookInSlotIfReady(pot, slot, player);
            return true;
        } else if (other.isEmpty()) {
            if (hasNoodle(pot)) {
                access.set(net.minecraft.world.item.ItemStack.EMPTY);
                tag.remove("noodles_data");
                playRemoveSound(player);
                return true;
            } else if (hasQuicklime(pot)) {
                access.set(new ItemStack(ModItems.QUICKLIME.get()));
                tag.putBoolean("has_quicklime", false);
                playRemoveSound(player);
                return true;
            }
        }
        return false;
    }

    public boolean overrideStackedOnOther(ItemStack pot, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }

        ItemStack other = slot.getItem();
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(pot);
        if (other.getItem() instanceof PackagedInstantNoodlesItem) {
            if (hasNoodle(pot)) {
                return false;
            }
            tag.put("noodles_data", saveSingleItem(other));
            other.shrink(1);
            slot.set(other);
            playInsertSound(player);
            cookOnCursorIfReady(pot, player);
            return true;
        } else if (isQuicklime(other.getItem())) {
            if (hasQuicklime(pot)) {
                return false;
            }
            tag.putBoolean("has_quicklime", true);
            other.shrink(1);
            slot.set(other);
            playInsertSound(player);
            cookOnCursorIfReady(pot, player);
            return true;
        } else if (other.is(Items.WATER_BUCKET)) {
            if (hasWater(pot)) {
                return false;
            }
            tag.putBoolean("has_water", true);
            slot.set(new ItemStack(Items.BUCKET));
            playWaterFillSound(player);
            cookOnCursorIfReady(pot, player);
            return true;
        } else if (other.isEmpty()) {
            if (hasNoodle(pot)) {
                slot.set(net.minecraft.world.item.ItemStack.EMPTY);
                tag.remove("noodles_data");
                playRemoveSound(player);
                return true;
            } else if (hasQuicklime(pot)) {
                slot.set(new ItemStack(ModItems.QUICKLIME.get()));
                tag.putBoolean("has_quicklime", false);
                playRemoveSound(player);
                return true;
            }
        }
        return false;
    }

    public String getDescriptionId(ItemStack stack) {
        String noodleType = getNoodleTypeKey(stack);
        if (noodleType != null) {
            return noodleType;
        }
        if (isUnhealthy(stack)) {
            return TextUtil.NOODLE_UNHEALTHY;
        }
        return super.getDescriptionId();
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, java.util.List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(hasQuicklime(stack) ? TextUtil.POT_HAS_QUICKLIME : TextUtil.POT_MISS_QUICKLIME)
                .withStyle(hasQuicklime(stack) ? ChatFormatting.GRAY : ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable(hasWater(stack) ? TextUtil.POT_HAS_WATER : TextUtil.POT_MISS_WATER)
                .withStyle(hasWater(stack) ? ChatFormatting.AQUA : ChatFormatting.DARK_RED));

        List<Item> noodles = getWorldNoodleItems(stack);
        if (noodles != null) {
            tooltip.add(Component.translatable(TextUtil.INGREDIENTS).withStyle(ChatFormatting.DARK_GRAY));
            for (Item item : noodles) {
                if (item != Items.AIR) {
                    tooltip.add(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.GRAY));
                }
            }
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    public static boolean hasNoodle(ItemStack stack) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        return tag != null && tag.contains("noodles_data");
    }

    public static boolean hasWater(ItemStack stack) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        return tag != null && tag.contains("has_water") && tag.getBoolean("has_water");
    }

    public static boolean hasQuicklime(ItemStack stack) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        return tag != null && tag.contains("has_quicklime") && tag.getBoolean("has_quicklime");
    }

    public static String getNoodleTypeKey(ItemStack stack) {
        List<Item> items = getWorldNoodleItems(stack);
        if (items == null) {
            return null;
        }
        if (containsAnyTagged(items, TagKeys.RAW_BEEF) && containsAnyItem(items, Items.CARROT) && containsAnyTagged(items, TagKeys.CABBAGE)) {
            return translationKey("braised_beef_noodle_soup");
        }
        if (containsAnyItem(items, Items.BROWN_MUSHROOM) && containsAnyItem(items, Items.CHICKEN) && containsAnyTagged(items, TagKeys.CABBAGE)) {
            return translationKey("stewed_chicken_noodle_with_mushroom");
        }
        if (containsAnyTagged(items, TagKeys.RAW_PORK) && containsAnyItem(items, Items.DRIED_KELP) && containsAnyItem(items, Items.EGG)) {
            return translationKey("tonkotsu_ramen");
        }
        return null;
    }

    static List<Item> getWorldNoodleItems(ItemStack stack) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        if (tag == null) {
            return null;
        }

        ItemStack noodles = tag.contains("noodles_data") ? net.minecraft.world.item.ItemStack.EMPTY : stack;
        CompoundTag ingredientTag = com.y271727uy.moderndelight.util.ItemNbt.get(noodles) == null ? null : com.y271727uy.moderndelight.util.ItemNbt.get(noodles).getCompound("instant_noodles_ingredients");
        if (ingredientTag == null) {
            return null;
        }

        List<Item> items = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            String key = "ingredients_" + i;
            if (!ingredientTag.contains(key)) {
                continue;
            }
            String id = ingredientTag.getString(key);
            if (id.isEmpty()) {
                continue;
            }
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.get(location);
            if (item != Items.AIR) {
                items.add(item);
            }
        }
        return items.isEmpty() ? null : items;
    }

    public static boolean isUnhealthy(ItemStack stack) {
        if (getNoodleTypeKey(stack) != null) {
            return false;
        }
        List<Item> items = getWorldNoodleItems(stack);
        if (items == null) {
            return false;
        }
        for (Item item : items) {
            if (!new net.minecraft.world.item.ItemStack(item).has(net.minecraft.core.component.DataComponents.FOOD)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isQuicklime(Item item) {
        return new ItemStack(item).is(TagKeys.QUICKLIMES);
    }

    private static boolean containsAnyItem(List<Item> items, Item required) {
        for (Item item : items) {
            if (item == required) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAnyTagged(List<Item> items, net.minecraft.tags.TagKey<Item> tag) {
        for (Item item : items) {
            if (new ItemStack(item).is(tag)) {
                return true;
            }
        }
        return false;
    }

    private static CompoundTag getOrCreateNoodlesData(CompoundTag potTag) {
        if (potTag.contains("noodles_data")) {
            return potTag.getCompound("noodles_data").copy();
        }
        return new CompoundTag();
    }

    private static CompoundTag saveSingleItem(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return new CompoundTag();
    }

    private static void cookInSlotIfReady(ItemStack pot, Slot slot, Player player) {
        if (!hasNoodle(pot) || !hasQuicklime(pot) || !hasWater(pot)) {
            return;
        }
        slot.set(createCookedPot(pot));
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.DIRTY_WRAPPING_PAPER.get()));
    }

    private static void cookOnCursorIfReady(ItemStack pot, Player player) {
        if (!hasNoodle(pot) || !hasQuicklime(pot) || !hasWater(pot)) {
            return;
        }
        ItemStack cooked = createCookedPot(pot);
        pot.shrink(1);
        player.getInventory().placeItemBackInInventory(cooked);
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.DIRTY_WRAPPING_PAPER.get()));
    }

    private static ItemStack createCookedPot(ItemStack pot) {
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(pot);
        ItemStack cooked = new ItemStack(ModItems.COOKED_PORTABLE_POT.get());
        com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(cooked).put("noodles_data", getOrCreateNoodlesData(tag));
        return cooked;
    }

    private static void playWaterFillSound(Player player) {
        player.playSound(SoundEvents.BOTTLE_FILL, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playRemoveSound(Player player) {
        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertSound(Player player) {
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    private static String translationKey(String id) {
        return "items." + ModernDelightMain.MOD_ID + ".packaged_instant_noodles." + id;
    }
}
