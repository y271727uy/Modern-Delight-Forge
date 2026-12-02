package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class ChargingPostScreen extends AbstractContainerScreen<ChargingPostScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/charging_post_gui.png");
    public ChargingPostScreen(ChargingPostScreenHandler handler, Inventory inventory, Component title) {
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
        renderPowerLevel(guiGraphics,x,y);
        b = mouseX >= x + 7 && mouseY >= y + 16 && mouseX <= x + 24 && mouseY <= y + 70;
    }
    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isWorking()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 62, y + 40, 0, 166, menu.getScaledProgress(), 15, 256, 256);
        }
    }
    private void renderPowerLevel(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.getPower() != 0){
            int offset = 53 - menu.getScaledPower();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 8, y + 17 + offset, 176, offset, 16, menu.getScaledPower(), 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(String.valueOf(menu.getPower() + " FE")),x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
