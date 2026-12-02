package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;

public class TeslaCoilScreen extends AbstractContainerScreen<TeslaCoilScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/tesla_coil_gui.png");

    public TeslaCoilScreen(TeslaCoilScreenHandler menu, Inventory inventory, Component title) {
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
        if (menu.getEfficiency() > 0){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+9, y+58, 176, 0, 25, 12, 256, 256);
        }
        if (menu.getEfficiency() > 0){
            guiGraphics.text(font, menu.getEfficiency() + "FE/S", x + 70, y + 38, 0xFFFFFFFF, true);
        } else {
            guiGraphics.text(font, menu.getEfficiency() + "FE/S", x + 70, y + 38, 0xFFFF0000, true);
        }
        renderSwitchButton(guiGraphics,mouseX,mouseY,x,y);
    }
    private void renderSwitchButton(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int x, int y) {
        boolean b = mouseX >= x + 152 && mouseY >= y + 58 && mouseX <= x + 166 && mouseY <= y + 68;
        if (menu.getShowParticle()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 152, y + 58, 176, 84, 15, 11, 256, 256);
            if (b){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 152, y + 58, 176, 95, 15, 11, 256, 256);
            }
        } else {
            if (b){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 152, y + 58, 191, 95, 15, 11, 256, 256);
            }
        }
    }
    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isSpectator()) {
            return super.mouseClicked(event, doubleClick);
        }
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        boolean b = mouseX >= x + 152 && mouseY >= y + 58 && mouseX <= x + 166 && mouseY <= y + 68;
        int[] array = new int[2];
        if (menu.getShowParticle()){
            if (b && button == 0){
                array[0] = 1;
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(),array);
                return true;
            }
        } else {
            if (b && button == 0){
                array[0] = 2;
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(),array);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
