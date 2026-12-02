package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.Objects;
import net.minecraft.core.Direction;

public class DeepFryBasketBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<DeepFryBasketBlockEntity>{
    public DeepFryBasketBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);
    }

    private void rotateToFacing(PoseStack matrices, Direction direction) {
        matrices.translate(0.5f, 0.0f, 0.5f);
        matrices.mulPose(Axis.YP.rotationDegrees(switch (direction) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        }));
        matrices.translate(-0.5f, 0.0f, -0.5f);
    }
}
