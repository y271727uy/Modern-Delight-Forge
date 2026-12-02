package com.y271727uy.moderndelight.block.crops;

import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SoybeanCropBlock extends CropBlock {
    public SoybeanCropBlock(Properties properties) {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(properties));
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.SOYBEAN.get();
    }

    /** Right-click a mature plant to harvest it in place. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionHand hand = InteractionHand.MAIN_HAND;
        boolean isMature = isMaxAge(state);
        if (!isMature && player.getItemInHand(hand).is(Items.BONE_MEAL)) {
            return InteractionResult.PASS;
        } else if (isMature) {
            Block.popResource(level, pos, new ItemStack(ModItems.SOYBEAN.get(), 1 + level.getRandom().nextInt(2)));
            level.setBlock(pos, getStateForAge(0), 3);
            player.playSound(SoundEvents.CROP_BREAK, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
