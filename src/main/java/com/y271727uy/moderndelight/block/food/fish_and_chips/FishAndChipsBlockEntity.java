package com.y271727uy.moderndelight.block.food.fish_and_chips;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.RenderUtil;

public class FishAndChipsBlockEntity extends BlockEntity implements GeoBlockEntity {
    public FishAndChipsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FISH_AND_CHIPS_BLOCK_ENTITY.get(), pos, state);
    }
    private static final RawAnimation STATE_1 = RawAnimation.begin().thenLoop("state1");
    private static final RawAnimation STATE_2 = RawAnimation.begin().thenLoop("state2");
    private static final RawAnimation STATE_3 = RawAnimation.begin().thenLoop("state3");
    private static final RawAnimation STATE_4 = RawAnimation.begin().thenLoop("state4");
    @Override
    public double getTick(Object blockEntity) {
        return software.bernie.geckolib.util.RenderUtil.getCurrentTick();
    }
    private final AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", state -> {
            BlockState blockState = this.getBlockState();
            int i = blockState.getValue(FishAndChipsBlock.BITES);
            switch (i){
                case 1 -> {
                    return state.setAndContinue(STATE_2);
                }
                case 2 -> {
                    return state.setAndContinue(STATE_3);
                }
                case 3 -> {
                    return state.setAndContinue(STATE_4);
                }
                default -> {
                    return state.setAndContinue(STATE_1);
                }
            }
        }));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
