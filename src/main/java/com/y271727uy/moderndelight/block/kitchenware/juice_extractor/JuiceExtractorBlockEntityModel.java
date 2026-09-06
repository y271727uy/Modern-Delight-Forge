package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

public class JuiceExtractorBlockEntityModel extends DefaultedBlockGeoModel<JuiceExtractorBlockEntity> {
    public JuiceExtractorBlockEntityModel() {
        super(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "juice_extractor"));
    }
}
