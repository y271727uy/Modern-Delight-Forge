package com.y271727uy.moderndelight.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class PlantBlock extends BushBlock {
    public static final MapCodec<PlantBlock> CODEC = simpleCodec(PlantBlock::new);

    public PlantBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

}

