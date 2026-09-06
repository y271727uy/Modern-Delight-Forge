package com.y271727uy.moderndelight.block.power.batteries;

import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class DimensionBatteryBlock extends AbstractBatteryBlock {
    public DimensionBatteryBlock(BlockBehaviour.Properties settings) {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(settings));
    }
    
    public long getMaxPower(){
        return 300000;
    }
    
    protected Block getBlock() {
        return ModBlocks.DIMENSION_BATTERY.get();
    }
    
    private static final VoxelShape SHAPED = Block.box(1,0,1,15,16,15);
    
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPED;
    }
    
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPED;
    }
    
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryBlockEntity(pos, state, getMaxPower());
    }
}
