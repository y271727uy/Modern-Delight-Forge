package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;

import java.util.List;

public class BiogasDigesterControllerScreen extends AbstractContainerScreen<BiogasDigesterControllerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/biogas_digester_controller_gui.png");
    public static final String UNAVAILABLE = "tooltips.moderndelight.biogas_digester_controller.unavailable";
    public static final String SIZE = "tooltips.moderndelight.biogas_digester_controller.size";
    public static final String GAS_VALUE = "tooltips.moderndelight.biogas_digester_controller.gas_value";
    public static final String MAX_GAS_VALUE = "tooltips.moderndelight.biogas_digester_controller.max_gas_value";

    public BiogasDigesterControllerScreen(BiogasDigesterControllerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b1;
    boolean b2;
    boolean b3;
    boolean b4;
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        guiGraphics.text(font, String.valueOf(menu.getSize()), x+70, y+22, 0xFFFFFFFF, true);
        guiGraphics.text(font, String.valueOf(menu.getGasValue()), x+70, y+38, 0xFF00FF00, true);
        guiGraphics.text(font, String.valueOf(menu.getSize() * 1000), x+70, y+54, 0xFFFF0000, true);
        b1 = mouseX >= x + 52 && mouseY >= y + 19 && mouseX <= x + 65 && mouseY <= y + 33;
        b2 = mouseX >= x + 52 && mouseY >= y + 35 && mouseX <= x + 65 && mouseY <= y + 49;
        b3 = mouseX >= x + 52 && mouseY >= y + 51 && mouseX <= x + 65 && mouseY <= y + 65;

        if (menu.getChecked()==1){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+9, y+58, 176, 0, 25, 12, 256, 256);
            b4 = false;
        } else {
            b4 = mouseX >= x + 9 && mouseY >= y + 58 && mouseX <= x + 33 && mouseY <= y + 69;
        }
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+161, y+5, 194, 13, 11, 11, 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (b1){
            guiGraphics.setComponentTooltipForNextFrame(font,List.of(Component.translatable(SIZE)),mouseX,mouseY);
        }
        if (b2){
            guiGraphics.setComponentTooltipForNextFrame(font,List.of(Component.translatable(GAS_VALUE)),mouseX,mouseY);
        }
        if (b3){
            guiGraphics.setComponentTooltipForNextFrame(font,List.of(Component.translatable(MAX_GAS_VALUE)),mouseX,mouseY);
        }
        if (b4){
            guiGraphics.setComponentTooltipForNextFrame(font,List.of(Component.translatable(UNAVAILABLE)),mouseX,mouseY);
        }
        super.extractTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
