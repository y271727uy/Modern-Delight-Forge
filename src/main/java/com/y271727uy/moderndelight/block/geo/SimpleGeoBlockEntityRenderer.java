package com.y271727uy.moderndelight.block.geo;

import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SimpleGeoBlockEntityRenderer<T extends BlockEntity & GeoBlockEntity> extends GeoBlockRenderer<T, BlockEntityRenderState> {
    public SimpleGeoBlockEntityRenderer(BlockEntityRendererProvider.Context context, String name) {
        super(context, new SimpleGeoBlockEntityModel<>(name));
    }
}
