package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;

public class ElectricWhiskItemModel extends DefaultedItemGeoModel<ElectricWhiskItem> {
    public ElectricWhiskItemModel() {
        super(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "electric_whisk"));
    }

    public ResourceLocation getModelResource(ElectricWhiskItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "geo/electric_whisk.geo.json");
    }

    public ResourceLocation getAnimationResource(ElectricWhiskItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/electric_whisk.animation.json");
    }

    @Override
    public ResourceLocation getTextureResource(ElectricWhiskItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/item/electric_whisk.png");
    }
}
