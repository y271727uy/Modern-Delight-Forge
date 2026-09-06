package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.geckolib.renderer.GeoBlockRenderer;

public class JuiceExtractorBlockEntityRender extends GeoBlockRenderer<JuiceExtractorBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> {
    public JuiceExtractorBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(context, new JuiceExtractorBlockEntityModel());
    }
}
