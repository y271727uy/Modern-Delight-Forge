package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class TrawlerScreen extends AbstractContainerScreen<TrawlerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/trawler_gui.png");
    private boolean hoveringBaitSlot;

    public TrawlerScreen(TrawlerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        hoveringBaitSlot = mouseX >= x + 80 && mouseY >= y + 16 && mouseX <= x + 95 && mouseY <= y + 31;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor context, int x, int y) {
        if (hoveringBaitSlot && menu.blockEntity.getItems().get(0).isEmpty()) {
            context.setTooltipForNextFrame(font, Component.translatable(TextUtil.TRAWLER_BAIT).withStyle(ChatFormatting.WHITE), x, y);
        }
        super.extractTooltip(context, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
    }
}
