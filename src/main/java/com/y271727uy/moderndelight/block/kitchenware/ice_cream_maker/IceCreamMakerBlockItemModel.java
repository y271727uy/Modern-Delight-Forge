package com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedItemGeoModel;

public class IceCreamMakerBlockItemModel extends DefaultedItemGeoModel<IceCreamMakerBlockItem> {
    public IceCreamMakerBlockItemModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "ice_cream_maker_item"));
    }

    public Identifier getAnimationResource(IceCreamMakerBlockItem animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/ice_cream_maker.animation.json");
    }
}
