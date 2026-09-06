package com.y271727uy.moderndelight.block.kitchenware.decor;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.Objects;

public class WoodenPlateBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<WoodenPlateBlockEntity> {
    public WoodenPlateBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);
    }
}
