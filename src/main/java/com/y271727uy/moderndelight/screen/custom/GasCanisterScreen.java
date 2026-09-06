package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;

public class GasCanisterScreen extends AbstractContainerScreen<GasCanisterScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/gas_canister_gui.png");
    public GasCanisterScreen(GasCanisterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) * 4 / 7;
    }
    protected void renderBg(net.minecraft.client.gui.GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }
    boolean b;


}
