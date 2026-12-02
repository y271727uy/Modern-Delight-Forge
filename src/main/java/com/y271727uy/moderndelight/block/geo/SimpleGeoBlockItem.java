package com.y271727uy.moderndelight.block.geo;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * Block item rendered with the block's GeckoLib model ({@code geckolib/models/<name>.geo.json},
 * {@code textures/block/<name>.png}); when {@code loopAnimation} is set it loops that animation from
 * {@code geckolib/animations/<name>.animation.json}. Its {@code items/<name>.json} uses the
 * {@code geckolib:geckolib} special model.
 */
public class SimpleGeoBlockItem extends BlockItem implements GeoItem {
    private final String name;
    private final RawAnimation loop;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SimpleGeoBlockItem(Block block, Properties properties, String name, @Nullable String loopAnimation) {
        super(block, properties);
        this.name = name;
        this.loop = loopAnimation != null ? RawAnimation.begin().thenLoop(loopAnimation) : null;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoItemRenderer<SimpleGeoBlockItem> renderer;

            @Override
            public GeoItemRenderer<?> getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new GeoItemRenderer<>(new ModGeoModel<SimpleGeoBlockItem>(name));
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (loop != null) {
            controllers.add(new AnimationController<SimpleGeoBlockItem>("main", state -> state.setAndContinue(loop)));
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
