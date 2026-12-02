package com.y271727uy.moderndelight.block.trawler;

import com.y271727uy.moderndelight.block.geo.SimpleGeoBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

/** Placed on top of the water source the player is looking at, like a lily pad. */
public class TrawlerBlockItem extends SimpleGeoBlockItem {
    public TrawlerBlockItem(Block block) {
        super(block, new Item.Properties(), "trawler", "static");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos waterPos = hit.getBlockPos();
        FluidState water = level.getFluidState(waterPos);
        if (!water.isSource() || !water.is(FluidTags.WATER)) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos targetPos = waterPos.above();
        if (!level.getBlockState(targetPos).canBeReplaced()) {
            return InteractionResultHolder.fail(stack);
        }
        BlockHitResult placementHit = new BlockHitResult(Vec3.atCenterOf(targetPos), Direction.UP, targetPos, false);
        BlockPlaceContext placementContext = new BlockPlaceContext(level, player, hand, stack, placementHit);
        BlockState placementState = getBlock().getStateForPlacement(placementContext);
        if (placementState == null || !placementState.canSurvive(level, targetPos)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            level.setBlock(targetPos, placementState, 3);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Nullable
    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos waterPos = context.getClickedPos();
        FluidState fluid = level.getFluidState(waterPos);
        if (!fluid.is(Fluids.WATER) || !fluid.isSource()) {
            return null;
        }
        BlockPos targetPos = waterPos.above();
        if (!level.getBlockState(targetPos).canBeReplaced(context)) {
            return null;
        }
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(targetPos), Direction.UP, targetPos, false);
        return new BlockPlaceContext(level, context.getPlayer(), context.getHand(), context.getItemInHand(), hit);
    }
}
