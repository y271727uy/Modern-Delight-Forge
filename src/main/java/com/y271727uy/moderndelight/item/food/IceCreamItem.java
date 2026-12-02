package com.y271727uy.moderndelight.item.food;

import com.y271727uy.moderndelight.util.enums.CreamFlavor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

import java.util.List;
import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;

public class IceCreamItem extends Item {
    public IceCreamItem() {
        super(com.y271727uy.moderndelight.util.RegistryIds.itemProps().food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3f).build()));
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        var nbt = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
        if(nbt != null && nbt.contains("flavor")){
            MutableComponent text = Component.translatable(CreamFlavor.TRANSLATION_KEY);
            text.append(Component.literal(":"));
            text.withStyle(net.minecraft.ChatFormatting.DARK_GRAY);
            tooltip.accept(text);
            int[] array = nbt.getIntArray("flavor").orElse(new int[0]);
            for (int i : array){
                tooltip.accept(Component.translatable(CreamFlavor.getFlavorByID(i).getTranslationKey()).withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        super.appendHoverText(stack, level, display, tooltip, context);
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 32;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player){
            if (!level.isClientSide()) {
                level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.PLAYER_BURP,
                        SoundSource.PLAYERS, 1.5f, 0.4f / level.getRandom().nextFloat() * 0.4f + 0.8f);
                var nbt  = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
                int hunger = CreamFlavor.getHungerFromFlavorNBT(nbt);
                if (nbt != null && nbt.contains("flavor")){
                    int[] array = nbt.getIntArray("flavor").orElse(new int[0]);
                    // Each scoop strengthens Frost Coat. Seasonings/tag effects come from the use-item Finish event.
                    int scoops = array.length;
                    if (scoops > 0) {
                        player.addEffect(new MobEffectInstance(ModEffectsAndPotions.FROST_COAT,
                                40 * 20 + (scoops * 20) * 20, scoops - 1));
                    }
                    for(int i : array){
                        CreamFlavor creamFlavor = CreamFlavor.getFlavorByID(i);
                        if (creamFlavor == CreamFlavor.GOLDEN_APPLE){
                            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0));
                            break;
                        }
                    }
                }
                player.getFoodData().eat(hunger + 2, 0.3F);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }

    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (user.canEat(false)){
            user.startUsingItem(hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
}
