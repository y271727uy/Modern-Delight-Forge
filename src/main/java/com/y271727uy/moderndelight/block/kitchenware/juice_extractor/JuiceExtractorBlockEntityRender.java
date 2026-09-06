package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class JuiceExtractorBlockEntityRender extends GeoBlockRenderer<JuiceExtractorBlockEntity> {
    public JuiceExtractorBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(new JuiceExtractorBlockEntityModel());
    }
}
