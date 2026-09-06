package com.y271727uy.moderndelight.block.power.alternator.wind_power;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedBlockGeoModel;

public class FanBladeBlockEntityModel extends DefaultedBlockGeoModel<FanBladeBlockEntity> {
    public FanBladeBlockEntityModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fan_blade"));
    }

    public Identifier getAnimationResource(FanBladeBlockEntity animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/fan_blade.animation.json");
    }
}
