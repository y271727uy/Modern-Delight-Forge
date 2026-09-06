package com.y271727uy.moderndelight.block.power.alternator.thermal_power;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedBlockGeoModel;

public class SterlingEngineBlockEntityModel extends DefaultedBlockGeoModel<SterlingEngineBlockEntity> {
    public SterlingEngineBlockEntityModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "sterling_engine"));
    }

    public Identifier getAnimationResource(SterlingEngineBlockEntity animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/sterling_engine.animation.json");
    }
}
