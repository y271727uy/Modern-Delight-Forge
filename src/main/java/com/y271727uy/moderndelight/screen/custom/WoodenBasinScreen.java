package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.WoodenBasinBlockEntity;
import com.y271727uy.moderndelight.screen.util.FluidStackRenderer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class WoodenBasinScreen extends AbstractContainerScreen<WoodenBasinScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/wooden_basin_gui.png");
    public WoodenBasinScreen(WoodenBasinScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
    private FluidStackRenderer fluidStackRenderer;
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        assignFluidStackRenderer();
    }
    protected void renderBg(net.minecraft.client.gui.GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }
    boolean b;

    private void assignFluidStackRenderer(){
        fluidStackRenderer = new FluidStackRenderer(WoodenBasinBlockEntity.MAX_FLUID_LEVEL,18,47);
    }

}
