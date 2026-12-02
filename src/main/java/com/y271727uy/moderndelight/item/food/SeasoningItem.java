package com.y271727uy.moderndelight.item.food;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.util.ModConfig;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SeasoningItem extends Item {
    public static final String SEASONING_NBT = "modern_delight_seasoning";
    public static final String SEASONING_PREFIX = "seasoning_";
    private static final int MAX_STORED_SEASONINGS = 15;

    private final List<MobEffectInstance> effects;

    public SeasoningItem(Properties properties, MobEffectInstance... effects) {
        super(properties);
        this.effects = List.copyOf(Arrays.asList(effects));
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        (TextUtil.generateToolTip(Component.translatable(TextUtil.SEASONING_TIP))).forEach(tooltip);
        super.appendHoverText(stack, level, display, tooltip, context);
    }

    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack seasoningStack = user.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack foodStack = user.getItemInHand(otherHand);

        if (foodStack.isEmpty()) {
            return tryEat(level, user, hand, seasoningStack);
        }
        if (level.isClientSide()) {
            return foodStack.has(net.minecraft.core.component.DataComponents.FOOD)
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }
        return applySeasoning(level, user, hand, seasoningStack, foodStack);
    }

    private InteractionResult tryEat(Level level, Player user, InteractionHand hand, ItemStack stack) {
        net.minecraft.world.food.FoodProperties food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
        if (food == null) {
            if (!level.isClientSide()) {
                user.sendOverlayMessage(Component.translatable(TextUtil.NEED_FOOD));
            }
            return InteractionResult.PASS;
        }
        if (user.canEat(food.canAlwaysEat())) {
            user.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    private InteractionResult applySeasoning(Level level, Player user, InteractionHand hand,
                                                             ItemStack seasoningStack, ItemStack foodStack) {
        if (!foodStack.has(net.minecraft.core.component.DataComponents.FOOD)) {
            user.sendOverlayMessage(Component.translatable(TextUtil.NEED_FOOD));
            return InteractionResult.PASS;
        }
        Item seasoningItem = seasoningStack.getItem();
        List<Item> currentSeasonings = getSeasonings(foodStack);
        if (foodStack.getItem() instanceof SeasoningItem
                || currentSeasonings.size() >= getMaxSeasoning()
                || currentSeasonings.contains(seasoningItem)) {
            user.sendOverlayMessage(Component.translatable(TextUtil.FAILED_SEASONING));
            return InteractionResult.FAIL;
        }
        int slot = findFreeSlot(foodStack);
        if (slot < 1) {
            user.sendOverlayMessage(Component.translatable(TextUtil.FAILED_SEASONING));
            return InteractionResult.FAIL;
        }
        int amount = Math.min(foodStack.getCount(), seasoningStack.getCount());
        if (amount <= 0) {
            return InteractionResult.FAIL;
        }
        ItemStack seasonedStack = foodStack.copy();
        seasonedStack.setCount(amount);
        String seasoningId = BuiltInRegistries.ITEM.getKey(seasoningItem).toString();
        com.y271727uy.moderndelight.util.ItemNbt.update(seasonedStack, root -> {
            CompoundTag nbt = root.getCompoundOrEmpty(SEASONING_NBT);
            nbt.putString(SEASONING_PREFIX + slot, seasoningId);
            root.put(SEASONING_NBT, nbt);
        });

        giveOrDrop(user, seasonedStack);
        if (!user.getAbilities().instabuild) {
            ItemStack remainder = com.y271727uy.moderndelight.util.ItemRemainders.craftingRemainder(seasoningStack);
            if (!remainder.isEmpty()) {
                giveOrDrop(user, remainder.copyWithCount(amount));
            }
            foodStack.shrink(amount);
            seasoningStack.shrink(amount);
        }
        user.getCooldowns().addCooldown(new ItemStack(this), 20);
        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 1.0F, level.getRandom().nextFloat() + 0.8F);
        return InteractionResult.SUCCESS;
    }

    private static void giveOrDrop(Player user, ItemStack stack) {
        if (!user.getInventory().add(stack.copy())) {
            user.drop(stack, false);
        }
    }

    @Nullable
    private static Item readSeasoning(CompoundTag nbt, int slot) {
        String key = SEASONING_PREFIX + slot;
        if (!nbt.contains(key)) {
            return null;
        }
        Identifier id = Identifier.tryParse(nbt.getStringOr(key, ""));
        if (id == null) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        return item == Items.AIR ? null : item;
    }

    public static List<Item> getSeasonings(ItemStack stack) {
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(stack, SEASONING_NBT);
        if (nbt == null) {
            return List.of();
        }
        List<Item> seasonings = new ArrayList<>();
        for (int i = 1; i <= MAX_STORED_SEASONINGS; i++) {
            Item item = readSeasoning(nbt, i);
            if (item != null) {
                seasonings.add(item);
            }
        }
        return seasonings;
    }

    private static int findFreeSlot(ItemStack foodStack) {
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(foodStack, SEASONING_NBT);
        for (int i = 1; i <= MAX_STORED_SEASONINGS; i++) {
            if (nbt == null || !nbt.contains(SEASONING_PREFIX + i)) {
                return i;
            }
        }
        return -1;
    }

    public static int getMaxSeasoning() {
        return Math.min(ModConfig.getMaxSeasonings(), MAX_STORED_SEASONINGS);
    }

    public List<MobEffectInstance> getEffects() {
        return effects;
    }
}
