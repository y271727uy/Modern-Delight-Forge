package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.gas_cooking_stove;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.util.registry_util.ModDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;
import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.advancement.util.StoveClickTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BurningGasCookingStoveBlock extends AbstractGasCookingStoveBlock {
    public BurningGasCookingStoveBlock() {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(state -> 12).noOcclusion()));
    }
    
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        for(int i = 0; i < 3; ++i) {
            double d = (double)pos.getX() + world.getRandom().nextDouble();
            double e = (double)pos.getY() +  world.getRandom().nextDouble() * 0.5 + 1;
            double f = (double)pos.getZ() +  world.getRandom().nextDouble();
            world.addParticle(ParticleTypes.LARGE_SMOKE, d, e, f, 0.0, 0.0, 0.0);
            world.addParticle(ParticleTypes.FLAME, d, e, f, 0.0, 0.0, 0.0);
        }
        if (world.getBlockState(pos.above()).getBlock() instanceof LayeredCauldronBlock){
            for (int i = 0;i < 3; ++i){
                double d = (double)pos.getX() + world.getRandom().nextDouble();
                double e = (double)pos.getY() +  world.getRandom().nextDouble() * 0.5 + 2;
                double f = (double)pos.getZ() +  world.getRandom().nextDouble();
                world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, d, e, f, -0.0625 + world.getRandom().nextDouble()/8, world.getRandom().nextDouble()/4, -0.0625 + world.getRandom().nextDouble()/8);
            }
        }
    }
    
    public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.fireImmune()) {
            entity.igniteForSeconds(entity.getRemainingFireTicks() + 2);
            if (entity.getRemainingFireTicks() == 0) {
                entity.igniteForSeconds(10);
            }
        }
        entity.hurt(ModDamageTypes.of(world,ModDamageTypes.TURNED_TO_ASHES), 2);
        super.stepOn(world, pos, state, entity);
    }
    
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide()){
            if (player instanceof ServerPlayer serverPlayer){
                ModCriteria.FAST_STOVE_CLICK.trigger(serverPlayer,
                        StoveClickTracker.recordClick(serverPlayer.getUUID()));
            }
            world.playSound(null, pos.getX() + .5f, pos.getY() + .5f, pos.getZ() + .5f,
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                    1.2f, world.getRandom().nextFloat()+0.5f);
            if (state.getValue(HAS_BRACKET)){
                world.setBlock(pos, ModBlocks.GAS_COOKING_STOVE.get().defaultBlockState().setValue(GasCookingStoveBlock.HAS_BRACKET,true), 3);
            } else {
                world.setBlock(pos, ModBlocks.GAS_COOKING_STOVE.get().defaultBlockState(), 3);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BurningGasCookingStoveBlockEntity(pos, state);
    }


    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.BURNING_GAS_COOKING_STOVE_BLOCK_ENTITY.get(),
                (world1, pos, state1, blockEntity) -> ((BurningGasCookingStoveBlockEntity)blockEntity).tick(world1, pos, state1));
    }
}
