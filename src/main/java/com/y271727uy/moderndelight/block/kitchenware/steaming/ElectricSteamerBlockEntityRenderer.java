package com.y271727uy.moderndelight.block.kitchenware.steaming;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class ElectricSteamerBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<ElectricSteamerBlockEntity> {
    public ElectricSteamerBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);

    }
}
