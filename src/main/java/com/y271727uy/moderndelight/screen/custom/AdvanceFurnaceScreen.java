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
import com.y271727uy.moderndelight.util.TextUtil;

public class AdvanceFurnaceScreen extends AbstractContainerScreen<AdvanceFurnaceScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/advance_furnace_gui.png");
    public static final String TOOLTIP = TextUtil.GET_EXP;
    public AdvanceFurnaceScreen(AdvanceFurnaceScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        titleLabelY -= 3;
        inventoryLabelY += 6;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (width - imageWidth) / 2;
        int y = (height - 172) / 2;
        int minX = x + 7;
        int minY = y + 51;
        int maxX = x + 41;
        int maxY = y + 62;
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
        int y = (height - 172) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, 175, 256, 256);
        renderProgressArrow1(guiGraphics, x, y);
        renderProgressArrow2(guiGraphics, x, y);
        renderProgressArrow3(guiGraphics, x, y);
        renderProgressArrow4(guiGraphics, x, y);
        renderBurnTime(guiGraphics, x, y);
        if (mouseX >= x + 7 && mouseX <= x + 41 && mouseY >= y + 51 && mouseY <= y + 62){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 6, y + 50, 176, 38, 36, 13, 256, 256);
            b = true;
        } else b = false;
        if (menu.getExperiences() <= 9999){
            guiGraphics.text(font, String.valueOf(menu.getExperiences()), x+8, y+52, 0xFF82FD64, true);
        } else {
            guiGraphics.text(font, "9999+", x+8, y+52, 0xFF82FD64, true);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (b){
            guiGraphics.setTooltipForNextFrame(this.font,Component.translatable(TOOLTIP),mouseX,mouseY);
        }
        super.extractTooltip(guiGraphics, mouseX, mouseY);
    }

    private void renderBurnTime(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isBurning()){
            int offset = 14 - menu.getScaledBurnTime();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 8, y + 15 + offset, 176, 24 + offset, 16, menu.getScaledBurnTime(), 256, 256);
        }
    }

    private void renderProgressArrow1(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting(0)){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 43, y + 37, 176, 0, 18, menu.getScaledProgress(0), 256, 256);
        }
    }
    private void renderProgressArrow2(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting(1)){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 79, y + 37, 176, 0, 18, menu.getScaledProgress(1), 256, 256);
        }
    }
    private void renderProgressArrow3(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting(2)){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 115, y + 37, 176, 0, 18, menu.getScaledProgress(2), 256, 256);
        }
    }
    private void renderProgressArrow4(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting(3)){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 151, y + 37, 176, 0, 18, menu.getScaledProgress(3), 256, 256);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
