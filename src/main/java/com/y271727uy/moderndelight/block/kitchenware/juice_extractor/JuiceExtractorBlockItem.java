package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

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

public class JuiceExtractorBlockItem extends BlockItem implements GeoItem {
    public JuiceExtractorBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps());
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = com.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private JuiceExtractorBlockItemRenderer renderer;

            public JuiceExtractorBlockItemRenderer getCustomRenderer() {
                if (this.renderer == null)
                    this.renderer = new JuiceExtractorBlockItemRenderer();
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("main", state -> state.setAndContinue(IDLE)));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
