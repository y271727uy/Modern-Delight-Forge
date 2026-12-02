package com.y271727uy.moderndelight.block.geo;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;

/**
 * GeckoLib 5 model of the mod: the geometry is {@code geckolib/models/<name>.geo.json}, the animations
 * {@code geckolib/animations/<name>.animation.json} and the texture {@code textures/<textureFolder>/<name>.png}.
 */
public class ModGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    private final Identifier id;
    private final Identifier texture;

    public ModGeoModel(String name) {
        this(name, "block");
    }

    public ModGeoModel(String name, String textureFolder) {
        this.id = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, name);
        this.texture = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/" + textureFolder + "/" + name + ".png");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return id;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(T animatable) {
        return id;
    }
}
