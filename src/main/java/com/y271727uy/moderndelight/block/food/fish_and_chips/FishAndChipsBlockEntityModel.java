package com.y271727uy.moderndelight.block.food.fish_and_chips;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedBlockGeoModel;

public class FishAndChipsBlockEntityModel extends DefaultedBlockGeoModel<FishAndChipsBlockEntity> {
    public FishAndChipsBlockEntityModel() {
        super(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fish_and_chips"));
    }

    public Identifier getAnimationResource(FishAndChipsBlockEntity animatable) {
        return Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "animations/fish_and_chips.animation.json");
    }
}
