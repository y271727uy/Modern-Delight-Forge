package com.y271727uy.moderndelight.block.food.fish_and_chips;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.geckolib.renderer.GeoBlockRenderer;

public class FishAndChipsBlockEntityRender extends GeoBlockRenderer<FishAndChipsBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> {
    public FishAndChipsBlockEntityRender(BlockEntityRendererProvider.Context context) {
        super(context, new FishAndChipsBlockEntityModel());
    }

}
