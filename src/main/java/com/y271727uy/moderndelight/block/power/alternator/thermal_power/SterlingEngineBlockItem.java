package com.y271727uy.moderndelight.block.power.alternator.thermal_power;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class SterlingEngineBlockItem extends BlockItem implements GeoItem {
    public SterlingEngineBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(1));
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }
    
    private final AnimatableInstanceCache cache = com.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private SterlingEngineBlockItemRenderer renderer;

            public SterlingEngineBlockItemRenderer getCustomRenderer() {
                if (this.renderer == null)
                    this.renderer = new SterlingEngineBlockItemRenderer();
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("main", state -> state.setAndContinue(RawAnimation.begin())));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
