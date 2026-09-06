package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedItemGeoModel;

public class JuiceExtractorBlockItemModel extends DefaultedItemGeoModel<JuiceExtractorBlockItem> {
    public JuiceExtractorBlockItemModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "juice_extractor_item"));
    }

    public Identifier getAnimationResource(JuiceExtractorBlockItem animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/juice_extractor.animation.json");
    }
}
