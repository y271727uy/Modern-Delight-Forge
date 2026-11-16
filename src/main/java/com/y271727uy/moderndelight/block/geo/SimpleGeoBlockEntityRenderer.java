package com.y271727uy.moderndelight.block.geo;

import net.minecraft.world.level.block.entity.BlockEntity;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class SimpleGeoBlockEntityRenderer<T extends BlockEntity & GeoBlockEntity> extends GeoBlockRenderer<T> {
    public SimpleGeoBlockEntityRenderer(String name, boolean animated) {
        super(new SimpleGeoBlockEntityModel<>(name, animated));
    }
}
