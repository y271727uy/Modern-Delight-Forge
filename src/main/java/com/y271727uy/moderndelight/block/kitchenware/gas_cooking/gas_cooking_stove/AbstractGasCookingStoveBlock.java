package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.gas_cooking_stove;


import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import javax.annotation.Nullable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractGasCookingStoveBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    public AbstractGasCookingStoveBlock(Properties settings) {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(settings));
        registerDefaultState(this.getStateDefinition().any()
                .setValue(WATERLOGGED,false).setValue(HAS_BRACKET, false));
    }
    private static final VoxelShape SHAPED = Block.box(2,0,2,14,16,14);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty HAS_BRACKET = BooleanProperty.create("has_bracket");

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED,HAS_BRACKET);
    }
    
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return updateBracket(defaultBlockState()
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER), context.getLevel(), context.getClickedPos());
    }
    
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader world, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos posFrom, BlockState newState, net.minecraft.util.RandomSource random) {
        if (Boolean.TRUE.equals(state.getValue(WATERLOGGED))) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        BlockState updatedState = updateBracket(state, world, pos);
        return direction == Direction.DOWN && !updatedState.canSurvive(world, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(updatedState, world, ticks, pos, direction, posFrom, newState, random);
    }
    
    public FluidState getFluidState(BlockState state) {
        return Boolean.TRUE.equals(state.getValue(WATERLOGGED)) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP);
    }

    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        world.setBlock(pos, updateBracket(state, world, pos), 3);
        super.setPlacedBy(world, pos, state, placer, itemStack);
    }

    protected BlockState updateBracket(BlockState state, LevelReader world, BlockPos pos) {
        BlockState aboveState = world.getBlockState(pos.above());
        boolean hasBracket = !aboveState.isAir() && !aboveState.isFaceSturdy(world, pos.above(), Direction.DOWN);
        return state.setValue(HAS_BRACKET, hasBracket);
    }

    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return SHAPED;
    }
    
    public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return SHAPED;
    }
    
    public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

}
