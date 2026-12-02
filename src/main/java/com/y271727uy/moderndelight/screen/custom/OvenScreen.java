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

public class OvenScreen extends AbstractContainerScreen<OvenScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/oven_gui.png");
    public OvenScreen(OvenScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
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
        int minX = x + 124;
        int minY = y + 55;
        int maxX = x + 158;
        int maxY = y + 66;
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
        renderBurnTime(guiGraphics, x, y);
        if (mouseX >= x + 124 && mouseX <= x + 158 && mouseY >= y + 55 && mouseY <= y + 66){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 123, y + 54, 0, 195, 36, 13, 256, 256);
            b = true;
        } else b = false;
        if (menu.getExperiences() <= 9999){
            guiGraphics.text(font, String.valueOf(menu.getExperiences()), x+125, y+56, 0xFF82FD64, true);
        } else {
            guiGraphics.text(font, "9999+", x+125, y+56, 0xFF82FD64, true);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.translatable(AdvanceFurnaceScreen.TOOLTIP),x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    private void renderBurnTime(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isBurning()){
            int offset = 11 - menu.getScaledBurnTime();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 47, y + 39 + offset, 0, 167 + offset, 18, menu.getScaledBurnTime(), 256, 256);
        }
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 95, y + 21, 0, 178, menu.getScaledProgress(), 17, 256, 256);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
