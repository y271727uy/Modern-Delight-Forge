package com.y271727uy.moderndelight.block.power.alternator.thermal_power;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.geckolib.renderer.GeoBlockRenderer;

public class SterlingEngineBlockEntityRender extends GeoBlockRenderer<SterlingEngineBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> {
    public SterlingEngineBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(context, new SterlingEngineBlockEntityModel());
    }
}
