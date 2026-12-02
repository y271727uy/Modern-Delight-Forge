package com.y271727uy.moderndelight.block.food;

import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.block_util.Drinkable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

import java.util.List;
import net.minecraft.stats.Stats;

public class GlassCupOfTeaBlockItem extends BlockItem implements Drinkable {
    public GlassCupOfTeaBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16).food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).build()));
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        tooltip.accept(Component.translatable(TextUtil.CAN_PLACE).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, display, tooltip, context);
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 32;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player && !level.isClientSide()) {
            drink(level, player);
            player.getInventory().add(new ItemStack(ModBlocks.GLASS_CUP.get().asItem()));
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }

    public int getHunger() {
        return ((GlassCupOfTeaBlock) getBlock()).getHunger();
    }

    public float getSaturationModifier() {
        return ((GlassCupOfTeaBlock) getBlock()).getSaturationModifier();
    }

    public List<MobEffectInstance> getEffects() {
        return ((GlassCupOfTeaBlock) getBlock()).getEffects();
    }

    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        return getItemStackTypedActionResult(user, hand);
    }
}

