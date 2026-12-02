package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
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

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b;
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        renderProgressArrow(guiGraphics, x, y);
        if (menu.isChecked()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+123, y+60, 176, 0, 25, 12, 256, 256);
        }
        b = mouseX >= x + 108 && mouseX <= x + 121 && mouseY >= y + 60 && mouseY <= y + 71;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(menu.getGasValue() + " L"),x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 64, y + 36, 0, 166, menu.getScaledProgress(), 18, 256, 256);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
