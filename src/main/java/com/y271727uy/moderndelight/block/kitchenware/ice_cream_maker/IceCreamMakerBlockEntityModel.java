package com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedBlockGeoModel;

public class IceCreamMakerBlockEntityModel extends DefaultedBlockGeoModel<IceCreamMakerBlockEntity> {
    public IceCreamMakerBlockEntityModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "ice_cream_maker"));
    }

    public Identifier getAnimationResource(IceCreamMakerBlockEntity animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/ice_cream_maker.animation.json");
    }
}
