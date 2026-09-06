package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class BiogasDigesterIOScreen extends AbstractContainerScreen<BiogasDigesterIOScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/biogas_digester_io_gui.png");
    public static final String UNAVAILABLE = "tooltips.moderndelight.biogas_digester_io.unavailable";
    public BiogasDigesterIOScreen(BiogasDigesterIOScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b;



}
