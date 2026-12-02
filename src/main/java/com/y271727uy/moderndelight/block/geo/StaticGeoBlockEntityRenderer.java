package com.y271727uy.moderndelight.block.geo;


import net.minecraft.core.registries.Registries;import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Renders a {@link StaticGeoBlockEntity} with {@code geo/<block>.geo.json} and {@code textures/block/<block>.png}. */
public class StaticGeoBlockEntityRenderer extends GeoBlockRenderer<StaticGeoBlockEntity> {
    public StaticGeoBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new Model());
    }

    private static class Model extends GeoModel<StaticGeoBlockEntity> {
        private static final ResourceLocation NO_ANIMATION =
                ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/none.animation.json");
        private final Map<String, ResourceLocation[]> cache = new ConcurrentHashMap<>();

        private ResourceLocation[] resources(StaticGeoBlockEntity animatable) {
            String name = BuiltInRegistries.BLOCK.getKey(animatable.getBlockState().getBlock()).getPath();
            return cache.computeIfAbsent(name, n -> new ResourceLocation[]{
                    ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "geo/" + n + ".geo.json"),
                    ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/block/" + n + ".png")});
        }

        @Override
        public ResourceLocation getModelResource(StaticGeoBlockEntity animatable) {
            return resources(animatable)[0];
        }

        @Override
        public ResourceLocation getTextureResource(StaticGeoBlockEntity animatable) {
            return resources(animatable)[1];
        }

        @Override
        public ResourceLocation getAnimationResource(StaticGeoBlockEntity animatable) {
            // Never looked up: these block entities register no animation controllers.
            return NO_ANIMATION;
        }
    }
}
