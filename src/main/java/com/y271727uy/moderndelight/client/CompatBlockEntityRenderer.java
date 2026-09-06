package com.y271727uy.moderndelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CompatBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, BlockEntityRenderState> {
    public CompatBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    public void submit(BlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
    }
}
