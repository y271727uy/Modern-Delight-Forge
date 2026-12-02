package com.y271727uy.moderndelight.fluid.custom;

import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.fluid.ModAbstractFluid;
import com.y271727uy.moderndelight.fluid.ModFluid;
import com.y271727uy.moderndelight.fluid.ModFluidTypes;
import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidType;

public abstract class CreamFluid extends ModAbstractFluid {
    public Fluid getFlowing() {
        return ModFluid.FLOWING_CREAM.get();
    }

    public Fluid getStill() {
        return ModFluid.STILL_CREAM.get();
    }

    public FluidType getFluidType() {
        return ModFluidTypes.CREAM_FLUID_TYPE.get();
    }

    public Item getBucketItem() {
        return ModItems.CREAM_BUCKET.get();
    }

    public int getTickDelay(LevelReader level) {
        return 100;
    }

    protected BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.CREAM_FLUID_BLOCK.get().defaultBlockState().setValue(BlockStateProperties.LEVEL, getLegacyLevel(state));
    }

    public Fluid getSource() {
        return ModFluid.STILL_CREAM.get();
    }

    public static class Flowing extends CreamFluid {
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        public int getAmount(FluidState fluidState) {
            return fluidState.getValue(LEVEL);
        }

        public boolean isSource(FluidState fluidState) {
            return false;
        }

        public Item getBucket() {
            return ModItems.CREAM_BUCKET.get();
        }
    }

    public static class Still extends CreamFluid {
        public int getAmount(FluidState fluidState) {
            return 5;
        }

        public boolean isSource(FluidState fluidState) {
            return true;
        }

        public Item getBucket() {
            return ModItems.CREAM_BUCKET.get();
        }
    }
}
