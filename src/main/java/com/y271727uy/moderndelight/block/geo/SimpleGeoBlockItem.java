package com.y271727uy.moderndelight.block.geo;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

import java.util.function.Consumer;

/**
 * Block item rendered with the block's GeckoLib model ({@code geo/<name>.geo.json},
 * {@code textures/block/<name>.png}); when {@code loopAnimation} is set it loops that animation from
 * {@code animations/<name>.animation.json}.
 */
public class SimpleGeoBlockItem extends BlockItem implements GeoItem {
    private final String name;
    private final boolean animated;
    private final RawAnimation loop;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SimpleGeoBlockItem(Block block, Properties properties, String name, @Nullable String loopAnimation) {
        super(block, properties);
        this.name = name;
        this.animated = loopAnimation != null;
        this.loop = animated ? RawAnimation.begin().thenLoop(loopAnimation) : null;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoItemRenderer<SimpleGeoBlockItem> renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new GeoItemRenderer<>(new Model(name, animated));
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (animated) {
            controllers.add(new AnimationController<>(this, state -> state.setAndContinue(loop)));
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    private static class Model extends DefaultedItemGeoModel<SimpleGeoBlockItem> {
        private final ResourceLocation model;
        private final ResourceLocation texture;
        private final ResourceLocation animation;

        Model(String name, boolean animated) {
            super(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, name + "_item"));
            this.model = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "geo/" + name + ".geo.json");
            this.texture = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/block/" + name + ".png");
            this.animation = animated ? ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/" + name + ".animation.json") : null;
        }

        @Override
        public ResourceLocation getModelResource(SimpleGeoBlockItem animatable) {
            return model;
        }

        @Override
        public ResourceLocation getTextureResource(SimpleGeoBlockItem animatable) {
            return texture;
        }

        @Override
        public ResourceLocation getAnimationResource(SimpleGeoBlockItem animatable) {
            return animation != null ? animation : super.getAnimationResource(animatable);
        }
    }
}
