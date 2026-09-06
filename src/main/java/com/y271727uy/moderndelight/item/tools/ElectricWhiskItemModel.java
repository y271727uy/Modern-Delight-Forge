package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedItemGeoModel;

public class ElectricWhiskItemModel extends DefaultedItemGeoModel<ElectricWhiskItem> {
    public ElectricWhiskItemModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "electric_whisk"));
    }

    public Identifier getAnimationResource(ElectricWhiskItem animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/electric_whisk.animation.json");
    }
}
