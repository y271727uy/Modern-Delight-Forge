package com.y271727uy.moderndelight.block.geo;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renders a {@link StaticGeoBlockEntity} with {@code geckolib/models/<block>.geo.json} and
 * {@code textures/block/<block>.png}.
 */
public class StaticGeoBlockEntityRenderer extends GeoBlockRenderer<StaticGeoBlockEntity, BlockEntityRenderState> {
    public StaticGeoBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new Model());
    }

    private static class Model extends GeoModel<StaticGeoBlockEntity> {
        private static final DataTicket<String> BLOCK_NAME = DataTicket.create(ModernDelightMain.MOD_ID + "_block_name", String.class);
        private final Map<String, Identifier[]> cache = new ConcurrentHashMap<>();

        private Identifier[] resources(GeoRenderState renderState) {
            String name = renderState.getOrDefaultGeckolibData(BLOCK_NAME, "clay_pot");
            return cache.computeIfAbsent(name, n -> new Identifier[]{
                    Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, n),
                    Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/block/" + n + ".png")});
        }

        @Override
        public void addAdditionalStateData(StaticGeoBlockEntity animatable, Object relatedObject, GeoRenderState renderState) {
            super.addAdditionalStateData(animatable, relatedObject, renderState);
            renderState.addGeckolibData(BLOCK_NAME, BuiltInRegistries.BLOCK.getKey(animatable.getBlockState().getBlock()).getPath());
        }

        @Override
        public Identifier getModelResource(GeoRenderState renderState) {
            return resources(renderState)[0];
        }

        @Override
        public Identifier getTextureResource(GeoRenderState renderState) {
            return resources(renderState)[1];
        }

        @Override
        public Identifier getAnimationResource(StaticGeoBlockEntity animatable) {
            // Never looked up: these block entities register no animation controllers.
            return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, BuiltInRegistries.BLOCK.getKey(animatable.getBlockState().getBlock()).getPath());
        }
    }
}
