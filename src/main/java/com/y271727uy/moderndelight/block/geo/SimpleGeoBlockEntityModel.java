package com.y271727uy.moderndelight.block.geo;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

/**
 * Block entity model that resolves {@code geo/<name>.geo.json}, {@code textures/block/<name>.png} and, when
 * animated, {@code animations/<name>.animation.json}.
 */
public class SimpleGeoBlockEntityModel<T extends BlockEntity & GeoBlockEntity> extends DefaultedBlockGeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animation;

    public SimpleGeoBlockEntityModel(String name, boolean animated) {
        super(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, name));
        this.model = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "geo/" + name + ".geo.json");
        this.texture = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/block/" + name + ".png");
        this.animation = animated ? ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/" + name + ".animation.json") : null;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animation != null ? animation : super.getAnimationResource(animatable);
    }
}
