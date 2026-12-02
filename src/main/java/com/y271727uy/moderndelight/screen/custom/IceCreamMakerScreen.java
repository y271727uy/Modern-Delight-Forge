package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.util.enums.CreamFlavor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;

public class IceCreamMakerScreen extends AbstractContainerScreen<IceCreamMakerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/ice_cream_maker_gui.png");
    public IceCreamMakerScreen(IceCreamMakerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }
    private IceCreamMakerBlockEntity.IceCream iceCream1;
    private IceCreamMakerBlockEntity.IceCream iceCream2;
    private IceCreamMakerBlockEntity.IceCream iceCream3;

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b1;
    boolean b2;
    boolean b3;
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(guiGraphics, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        iceCream1 = menu.getIceCream1();
        iceCream2 = menu.getIceCream2();
        iceCream3 = menu.getIceCream3();

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        renderPower(guiGraphics,x,y);
        renderArrow(guiGraphics,x,y);
        renderIceCream1(guiGraphics,x,y,mouseX,mouseY);
        renderIceCream2(guiGraphics,x,y,mouseX,mouseY);
        renderIceCream3(guiGraphics,x,y,mouseX,mouseY);
        b1 = mouseX >= x + 87 && mouseX <= x + 107 && mouseY >= y + 17 && mouseY <= y + 62;
        b2 = mouseX >= x + 114 && mouseX <= x + 134 && mouseY >= y + 17 && mouseY <= y + 62;
        b3 = mouseX >= x + 141 && mouseX <= x + 161 && mouseY >= y + 17 && mouseY <= y + 62;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (b1){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(iceCream1.getAmount()+" mL"),
                    mouseX,mouseY);
        }
        if (b2){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(iceCream2.getAmount()+" mL"),
                    mouseX,mouseY);
        }
        if (b3){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(iceCream3.getAmount()+" mL"),
                    mouseX,mouseY);
        }
        super.extractTooltip(guiGraphics, mouseX, mouseY);
    }

    private void renderPower(GuiGraphicsExtractor guiGraphics, int x, int y){
        if (menu.isPowered()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 9, y + 30, 176, 25, 12, 25, 256, 256);
        }
    }
    private void renderArrow(GuiGraphicsExtractor guiGraphics,int x,int y){
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 63, y + 22, 176, 50, menu.getScaledProgress(), 42, 256, 256);
    }
    private void renderIceCream1(GuiGraphicsExtractor guiGraphics,int x,int y,int mouseX,int mouseY){
        int height = iceCream1.getAmount() * 46 / 1000;
        int fix = 46 - height;
        boolean area = mouseX >= x + 93 && mouseY >= y + 65 && mouseX <= x + 101 && mouseY <= y + 73;
        if (iceCream1.getFlavor() != CreamFlavor.NULL){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 87, y + 17 + fix, 21 * iceCream1.getFlavor().getId(), 166, 21, height, 256, 256);
        }
        if (iceCream1.isSelected()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+93, y+65, 185, 0, 9, 9, 256, 256);
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+93, y+65, 194, 0, 9, 9, 256, 256);
            }
        } else {
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+93, y+65, 176, 0, 9, 9, 256, 256);
            }
        }
    }
    private void renderIceCream2(GuiGraphicsExtractor guiGraphics,int x,int y,int mouseX,int mouseY){
        int height = iceCream2.getAmount() * 46 / 1000;
        int fix = 46 - height;
        boolean area = mouseX >= x + 120 && mouseY >= y + 65 && mouseX <= x + 128 && mouseY <= y + 73;
        if (iceCream2.getFlavor() != CreamFlavor.NULL){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 114, y + 17 + fix, 21 * iceCream2.getFlavor().getId(), 166, 21, height, 256, 256);
        }
        if (iceCream2.isSelected()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+120, y+65, 185, 0, 9, 9, 256, 256);
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+120, y+65, 194, 0, 9, 9, 256, 256);
            }
        } else {
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+120, y+65, 176, 0, 9, 9, 256, 256);
            }
        }
    }
    private void renderIceCream3(GuiGraphicsExtractor guiGraphics,int x,int y,int mouseX,int mouseY){
        int height = iceCream3.getAmount() * 46 / 1000;
        int fix = 46 - height;
        boolean area = mouseX >= x + 147 && mouseY >= y + 65 && mouseX <= x + 155 && mouseY <= y + 73;
        if (iceCream3.getFlavor() != CreamFlavor.NULL){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 141, y + 17 + fix, 21 * iceCream3.getFlavor().getId(), 166, 21, height, 256, 256);
        }
        if (iceCream3.isSelected()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+147, y+65, 185, 0, 9, 9, 256, 256);
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+147, y+65, 194, 0, 9, 9, 256, 256);
            }
        } else {
            if (area){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+147, y+65, 176, 0, 9, 9, 256, 256);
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
        boolean area1 = mouseX >= x + 93 && mouseY >= y + 65 && mouseX <= x + 101 && mouseY <= y + 73;
        boolean area2 = mouseX >= x + 120 && mouseY >= y + 65 && mouseX <= x + 128 && mouseY <= y + 73;
        boolean area3 = mouseX >= x + 147 && mouseY >= y + 65 && mouseX <= x + 155 && mouseY <= y + 73;
        int[] array = new int[1];
        if (area1){
            array[0] = 1;
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(),array);
            return true;
        }
        if (area2){
            array[0] = 2;
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(),array);
            return true;
        }
        if (area3){
            array[0] = 3;
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(),array);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
}
