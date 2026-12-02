package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

public class WindTurbineControllerScreen extends AbstractContainerScreen<WindTurbineControllerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/wind_turbine_controller_gui.png");

    public WindTurbineControllerScreen(WindTurbineControllerScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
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

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        if (menu.getYLevel() >= 200){
            guiGraphics.text(font, String.valueOf(menu.getYLevel()), x + 81, y + 22, 0xFF1FFF00, true);
        } else if (menu.getYLevel() <= 0) {
            guiGraphics.text(font, String.valueOf(menu.getYLevel()), x + 81, y + 22, 0xFFE50000, true);
        } else {
            guiGraphics.text(font, String.valueOf(menu.getYLevel()), x + 81, y + 22, 0xFFFFFFFF, true);
        }
        guiGraphics.text(font, menu.getEfficiency() + "FE/S", x + 70, y + 38, 0xFFFFFFFF, true);
        if (menu.getChecked()==1){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+9, y+58, 176, 0, 25, 12, 256, 256);
        }
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
