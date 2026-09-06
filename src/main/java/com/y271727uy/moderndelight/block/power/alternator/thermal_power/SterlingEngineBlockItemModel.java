package com.y271727uy.moderndelight.block.power.alternator.thermal_power;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedItemGeoModel;

public class SterlingEngineBlockItemModel extends DefaultedItemGeoModel<SterlingEngineBlockItem> {
    public SterlingEngineBlockItemModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "sterling_engine_item"));
    }

    public Identifier getAnimationResource(SterlingEngineBlockItem animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/sterling_engine.animation.json");
    }
}
