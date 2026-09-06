package com.y271727uy.moderndelight.block.power.alternator.wind_power;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.geckolib.renderer.GeoBlockRenderer;

public class FanBladeBlockEntityRender extends GeoBlockRenderer<FanBladeBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> {
    public FanBladeBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(context, new FanBladeBlockEntityModel());
    }
}
