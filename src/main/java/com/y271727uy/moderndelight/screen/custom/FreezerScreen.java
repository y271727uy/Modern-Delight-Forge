package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.packet.SpawnXPC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;

public class FreezerScreen extends AbstractContainerScreen<FreezerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/freezer_gui.png");
    public FreezerScreen(FreezerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        int minX = x + 116;
        int minY = y + 35;
        int maxX = x + 150;
        int maxY = y + 46;
        if (mouseX >= minX && mouseX <= maxX &&
                mouseY >= minY && mouseY <= maxY && button == 0){
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && !mc.player.isSpectator()) {
                if (menu.getExperiences() != 0){
                    mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(),1.0f,1.0f);
                    SpawnXPC2SPacket.send(menu.blockEntity.getBlockPos());
                } else {
                    return false;
                }
            }
            return true;
        } else {
            return super.mouseClicked(event, doubleClick);
        }
    }
    boolean b;
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        renderProgressArrow(guiGraphics, x, y);
        renderCoolTime(guiGraphics, x, y);
        if (mouseX >= x + 116 && mouseX <= x + 150 && mouseY >= y + 35 && mouseY <= y + 46){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 115, y + 34, 191, 0, 36, 13, 256, 256);
            b = true;
        } else b = false;
        if (menu.getExperiences() <= 9999){
            guiGraphics.text(font, String.valueOf(menu.getExperiences()), x+117, y+36, 0xFF82FD64, true);
        } else {
            guiGraphics.text(font, "9999+", x+117, y+36, 0xFF82FD64, true);
        }
    }

    private void renderCoolTime(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCooling()){
            int offset = 16 - menu.getScaledCoolTime();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 136, y + 52 + offset, 188, offset, 3, menu.getScaledCoolTime(), 256, 256);
        }
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 154, y + 34, 176, 0, 12, menu.getScaledProgress(), 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.translatable(AdvanceFurnaceScreen.TOOLTIP),x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
