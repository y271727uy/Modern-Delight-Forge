package com.y271727uy.moderndelight.block.kitchenware.gas_cooking;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.tag.TagKeys;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BakingTrayBlockEntityRenderer extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<BakingTrayBlockEntity> {
    public BakingTrayBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        super(context);
    }


    private boolean isFlat(Item item) {
        return new ItemStack(item).is(TagKeys.FLAT_ON_BAKING_TRAY);
    }
}
