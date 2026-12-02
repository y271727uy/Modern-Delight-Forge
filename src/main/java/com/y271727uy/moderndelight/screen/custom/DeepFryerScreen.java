package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class DeepFryerScreen extends AbstractContainerScreen<DeepFryerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/deep_fryer_gui.png");
    public DeepFryerScreen(DeepFryerScreenHandler handler, Inventory inventory, Component title) {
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

        renderProgressArrow1(guiGraphics, x, y);
        renderProgressArrow2(guiGraphics, x, y);
        renderProgressArrow3(guiGraphics, x, y);
        renderProgressArrow4(guiGraphics, x, y);
        renderOilLevel(guiGraphics,x,y);
        if (menu.isBurning()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 80, y + 48, 0, 167, 18, 11, 256, 256);
        }
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+161, y+5, 194, 13, 11, 11, 256, 256);
        }
        b = mouseX >= x + 126 && mouseX <= x + 131 && mouseY >= y + 20 && mouseY <= y + 45;
    }
    private void renderOilLevel(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.hasOil()){
            int offset = 24 - menu.getScaledOilLevel();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 127, y + 21 + offset, 176, offset, 4, menu.getScaledOilLevel(), 256, 256);
        }
    }
    private void renderProgressArrow1(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 54, y + 41, 0, 178, menu.getScaledProgress(0), 4, 256, 256);
    }
    private void renderProgressArrow2(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 72, y + 41, 0, 178, menu.getScaledProgress(1), 4, 256, 256);
    }
    private void renderProgressArrow3(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 90, y + 41, 0, 178, menu.getScaledProgress(2), 4, 256, 256);
    }
    private void renderProgressArrow4(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 108, y + 41, 0, 178, menu.getScaledProgress(3), 4, 256, 256);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(menu.getOil()+" mB"),x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
