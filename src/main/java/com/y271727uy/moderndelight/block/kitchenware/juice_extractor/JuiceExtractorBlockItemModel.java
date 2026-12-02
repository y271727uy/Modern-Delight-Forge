package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;

public class JuiceExtractorBlockItemModel extends DefaultedItemGeoModel<JuiceExtractorBlockItem> {
    public JuiceExtractorBlockItemModel() {
        super(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "juice_extractor_item"));
    }

    public ResourceLocation getModelResource(JuiceExtractorBlockItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "geo/juice_extractor.geo.json");
    }

    public ResourceLocation getAnimationResource(JuiceExtractorBlockItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/juice_extractor.animation.json");
    }

    @Override
    public ResourceLocation getTextureResource(JuiceExtractorBlockItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/block/juice_extractor.png");
    }
}
