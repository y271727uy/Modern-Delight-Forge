package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BambooSteamerScreen extends AbstractContainerScreen<BambooSteamerScreenHandler> {
    private static final Identifier TEXTURE_1 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer_gui.png");
    private static final Identifier TEXTURE_2 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer2_gui.png");
    private static final Identifier TEXTURE_3 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer3_gui.png");
    private static final Identifier TEXTURE_4 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer4_gui.png");
    public BambooSteamerScreen(BambooSteamerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }


    private Identifier getTexture(int currentLayer){
        return switch (currentLayer){
            case 2 -> TEXTURE_2;
            case 3 -> TEXTURE_3;
            case 4 -> TEXTURE_4;
            default -> TEXTURE_1;
        };
    }
}
