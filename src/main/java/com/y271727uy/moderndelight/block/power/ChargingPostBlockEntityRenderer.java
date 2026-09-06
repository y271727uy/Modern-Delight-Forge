package com.y271727uy.moderndelight.block.power;

import com.y271727uy.moderndelight.block.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.util.Objects;

public class ChargingPostBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<ChargingPostBlockEntity> {
    public ChargingPostBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);

    }
}
