package com.y271727uy.moderndelight.block.trawler;

import net.minecraft.world.InteractionResult;
import com.y271727uy.moderndelight.block.geo.SimpleGeoBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;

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
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps(), "trawler", "static");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockPos waterPos = hit.getBlockPos();
        FluidState water = level.getFluidState(waterPos);
        if (!water.isSource() || !water.is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }
        BlockPos targetPos = waterPos.above();
        if (!level.getBlockState(targetPos).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        BlockHitResult placementHit = new BlockHitResult(Vec3.atCenterOf(targetPos), Direction.UP, targetPos, false);
        BlockPlaceContext placementContext = new BlockPlaceContext(level, player, hand, stack, placementHit);
        BlockState placementState = getBlock().getStateForPlacement(placementContext);
        if (placementState == null || !placementState.canSurvive(level, targetPos)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            level.setBlock(targetPos, placementState, 3);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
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
