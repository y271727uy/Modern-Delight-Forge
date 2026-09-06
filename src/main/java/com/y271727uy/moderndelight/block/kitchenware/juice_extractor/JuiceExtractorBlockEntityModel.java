package com.y271727uy.moderndelight.block.kitchenware.juice_extractor;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedBlockGeoModel;

public class JuiceExtractorBlockEntityModel extends DefaultedBlockGeoModel<JuiceExtractorBlockEntity> {
    public JuiceExtractorBlockEntityModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "juice_extractor"));
    }
}
