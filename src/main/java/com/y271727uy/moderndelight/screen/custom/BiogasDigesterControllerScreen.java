package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class BiogasDigesterControllerScreen extends AbstractContainerScreen<BiogasDigesterControllerScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/biogas_digester_controller_gui.png");
    public static final String UNAVAILABLE = "tooltips.moderndelight.biogas_digester_controller.unavailable";
    public static final String SIZE = "tooltips.moderndelight.biogas_digester_controller.size";
    public static final String GAS_VALUE = "tooltips.moderndelight.biogas_digester_controller.gas_value";
    public static final String MAX_GAS_VALUE = "tooltips.moderndelight.biogas_digester_controller.max_gas_value";

    public BiogasDigesterControllerScreen(BiogasDigesterControllerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    protected void renderBg(net.minecraft.client.gui.GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }
    boolean b1;
    boolean b2;
    boolean b3;
    boolean b4;


}
