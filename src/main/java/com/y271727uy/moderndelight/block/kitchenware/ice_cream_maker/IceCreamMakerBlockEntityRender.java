package com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.geckolib.renderer.GeoBlockRenderer;

public class IceCreamMakerBlockEntityRender extends GeoBlockRenderer<IceCreamMakerBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> {
    public IceCreamMakerBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(context, new IceCreamMakerBlockEntityModel());
    }

}
