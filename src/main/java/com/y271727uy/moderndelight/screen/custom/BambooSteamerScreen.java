package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class BambooSteamerScreen extends AbstractContainerScreen<BambooSteamerScreenHandler> {
    private static final Identifier TEXTURE_1 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer_gui.png");
    private static final Identifier TEXTURE_2 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer2_gui.png");
    private static final Identifier TEXTURE_3 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer3_gui.png");
    private static final Identifier TEXTURE_4 = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/bamboo_steamer4_gui.png");
    public BambooSteamerScreen(BambooSteamerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }


    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        int layer = menu.getCurrentLayer();
        switch (layer){
            case 1 -> {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x, y, 0, 0, imageWidth, imageHeight, 256, 256);
                if (menu.isCovered()){
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x + 151, y + 57, 176, 11, 18, 2, 256, 256);
                }
                renderProgressArrow(guiGraphics,x+71,y+25,0,layer);
                renderProgressArrow(guiGraphics,x+89,y+25,1,layer);
                renderProgressArrow(guiGraphics,x+71,y+43,2,layer);
                renderProgressArrow(guiGraphics,x+89,y+43,3,layer);
            }
            case 2 -> {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x, y, 0, 0, imageWidth, imageHeight, 256, 256);
                if (menu.isCovered()){
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x + 151, y + 53, 176, 11, 18, 2, 256, 256);
                }
                renderProgressArrow(guiGraphics,x+52,y+25,0,layer);
                renderProgressArrow(guiGraphics,x+70,y+25,1,layer);
                renderProgressArrow(guiGraphics,x+52,y+43,2,layer);
                renderProgressArrow(guiGraphics,x+70,y+43,3,layer);
                renderProgressArrow(guiGraphics,x+91,y+25,4,layer);
                renderProgressArrow(guiGraphics,x+109,y+25,5,layer);
                renderProgressArrow(guiGraphics,x+91,y+43,6,layer);
                renderProgressArrow(guiGraphics,x+109,y+43,7,layer);
            }
            case 3 -> {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x, y, 0, 0, imageWidth, imageHeight, 256, 256);
                if (menu.isCovered()){
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x + 151, y + 49, 176, 11, 18, 2, 256, 256);
                }
                renderProgressArrow(guiGraphics,x+33,y+25,0,layer);
                renderProgressArrow(guiGraphics,x+51,y+25,1,layer);
                renderProgressArrow(guiGraphics,x+33,y+43,2,layer);
                renderProgressArrow(guiGraphics,x+51,y+43,3,layer);
                renderProgressArrow(guiGraphics,x+72,y+25,4,layer);
                renderProgressArrow(guiGraphics,x+90,y+25,5,layer);
                renderProgressArrow(guiGraphics,x+72,y+43,6,layer);
                renderProgressArrow(guiGraphics,x+90,y+43,7,layer);
                renderProgressArrow(guiGraphics,x+111,y+25,8,layer);
                renderProgressArrow(guiGraphics,x+129,y+25,9,layer);
                renderProgressArrow(guiGraphics,x+111,y+43,10,layer);
                renderProgressArrow(guiGraphics,x+129,y+43,11,layer);
            }
            case 4 -> {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x, y, 0, 0, imageWidth, imageHeight, 256, 256);
                if (menu.isCovered()){
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x + 151, y + 45, 176, 11, 18, 2, 256, 256);
                }
                renderProgressArrow(guiGraphics,x+7,y+25,0,layer);
                renderProgressArrow(guiGraphics,x+25,y+25,1,layer);
                renderProgressArrow(guiGraphics,x+7,y+43,2,layer);
                renderProgressArrow(guiGraphics,x+25,y+43,3,layer);
                renderProgressArrow(guiGraphics,x+43,y+25,4,layer);
                renderProgressArrow(guiGraphics,x+61,y+25,5,layer);
                renderProgressArrow(guiGraphics,x+43,y+43,6,layer);
                renderProgressArrow(guiGraphics,x+61,y+43,7,layer);
                renderProgressArrow(guiGraphics,x+79,y+25,8,layer);
                renderProgressArrow(guiGraphics,x+97,y+25,9,layer);
                renderProgressArrow(guiGraphics,x+79,y+43,10,layer);
                renderProgressArrow(guiGraphics,x+97,y+43,11,layer);
                renderProgressArrow(guiGraphics,x+115,y+25,12,layer);
                renderProgressArrow(guiGraphics,x+133,y+25,13,layer);
                renderProgressArrow(guiGraphics,x+115,y+43,14,layer);
                renderProgressArrow(guiGraphics,x+133,y+43,15,layer);
            }
        }
        if (menu.isHeated()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(layer), x + 151, y + 65, 176, 0, 18, 11, 256, 256);
        }
        if (menu.getLayer() != 0){
            guiGraphics.text(font, String.valueOf(menu.getLayer()), x + 157, y + 10, 0xFFFFFFFF, true);
        } else {
            guiGraphics.text(font, String.valueOf(0), x + 157, y + 10, 0xFFFF0000, true);
        }
    }
    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y, int slot, int currentLayer) {
        if (menu.getScaledProgress(slot) != 0){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, getTexture(currentLayer), x, y, 176, 123, menu.getScaledProgress(slot), 16, 256, 256);
        }
    }
    private Identifier getTexture(int currentLayer){
        return switch (currentLayer){
            case 2 -> TEXTURE_2;
            case 3 -> TEXTURE_3;
            case 4 -> TEXTURE_4;
            default -> TEXTURE_1;
        };
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
