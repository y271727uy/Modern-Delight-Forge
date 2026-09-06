package com.y271727uy.moderndelight.block.power.alternator.thermal_power;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.function.Consumer;

public class SterlingEngineBlockItem extends BlockItem implements GeoItem {
    public SterlingEngineBlockItem(Block block) {
        super(block, new Item.Properties().stacksTo(1));
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }
    
    private final AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private SterlingEngineBlockItemRenderer renderer;

            public SterlingEngineBlockItemRenderer getGeoItemRenderer() {
                if (this.renderer == null)
                    this.renderer = new SterlingEngineBlockItemRenderer();
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", state -> state.setAndContinue(RawAnimation.begin())));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
