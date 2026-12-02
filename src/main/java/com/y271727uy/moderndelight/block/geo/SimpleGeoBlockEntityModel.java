package com.y271727uy.moderndelight.block.geo;

import com.geckolib.animatable.GeoBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Block entity model resolving {@code geckolib/models/<name>.geo.json}, {@code textures/block/<name>.png} and
 * {@code geckolib/animations/<name>.animation.json}.
 */
public class SimpleGeoBlockEntityModel<T extends BlockEntity & GeoBlockEntity> extends ModGeoModel<T> {
    public SimpleGeoBlockEntityModel(String name) {
        super(name);
    }
}
