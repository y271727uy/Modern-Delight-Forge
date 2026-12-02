package com.y271727uy.moderndelight.item.food;

import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;

public class SunFlowerSeedItem extends Item {
    public SunFlowerSeedItem() {
        super(com.y271727uy.moderndelight.util.RegistryIds.itemProps());
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 10;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player){
            player.getCooldowns().addCooldown(new net.minecraft.world.item.ItemStack(this), 8);
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.PLAYER_BURP,
                    SoundSource.PLAYERS, 1.5f, 0.4f / level.getRandom().nextFloat() * 0.4f + 0.8f);
            if (!level.isClientSide()) {
                ItemEntity itemEntity = new ItemEntity(level,user.getX(),user.getEyeY(),user.getZ(), new ItemStack(ModItems.SUNFLOWER_SEED_PEEL.get()));
                itemEntity.setDeltaMovement(user.getViewVector(1.0F).scale(0.5));
                itemEntity.setPickUpDelay(20);
                level.addFreshEntity(itemEntity);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.addItem(new ItemStack(ModItems.SUNFLOWER_SEED_PULP.get()));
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
