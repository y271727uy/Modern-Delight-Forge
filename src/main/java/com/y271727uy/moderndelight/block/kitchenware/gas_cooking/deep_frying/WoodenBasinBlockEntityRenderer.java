package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.Objects;

public class WoodenBasinBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<WoodenBasinBlockEntity> {
    public WoodenBasinBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);
    }
}
