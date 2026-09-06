package com.y271727uy.moderndelight.block.kitchenware.steaming;

import com.mojang.blaze3d.vertex.PoseStack;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.util.ArrayList;
import java.util.List;

public class BambooGrateBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<BambooGrateBlockEntity> {
    public BambooGrateBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);
    }
}
