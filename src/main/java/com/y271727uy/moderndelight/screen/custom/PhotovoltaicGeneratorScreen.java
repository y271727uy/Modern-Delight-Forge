package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

import java.util.Objects;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PhotovoltaicGeneratorScreen extends AbstractContainerScreen<PhotovoltaicGeneratorScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/photovoltaic_generator_gui.png");
    public PhotovoltaicGeneratorScreen(PhotovoltaicGeneratorScreenHandler handler, Inventory inventory, Component title) {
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
        renderYText(guiGraphics, x, y);
        renderPowerLevel(guiGraphics,x,y);
        renderDayNightIcon(guiGraphics, x, y);
        if (menu.isWorking()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 148, y + 14, 192, 0, 12, 12, 256, 256);
        }
        if (menu.isInSlowMode()){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 135, y + 14, 192, 12, 12, 12, 256, 256);
        }
        b = mouseX >= x + 17 && mouseX <= x + 32 && mouseY >= y + 15 && mouseY <= y + 67;
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+161, y+5, 192, 37, 11, 11, 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (b){
            guiGraphics.setTooltipForNextFrame(font,Component.literal(String.valueOf(menu.getPower()+" FE")),
                    x,y);
        }
        super.extractTooltip(guiGraphics, x, y);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15 && button == 0){
            Minecraft.getInstance().setScreen(new TipScreen(ModBlocks.ELECTRICIANS_DESK.get().getName(),
                    Minecraft.getInstance().screen,menu.blockEntity));
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void renderYText(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.getYValue() > 0){
            guiGraphics.text(font, String.valueOf(menu.getYValue()), x + 70, y + 57, 0xFFFFFFFF, true);
        } else {
            guiGraphics.text(font, String.valueOf(menu.getYValue()), x + 70, y + 57, 0xFFFF0000, true);
        }
    }

    private void renderDayNightIcon(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.blockEntity.getLevel() != null && !menu.blockEntity.getLevel().dimensionType().hasFixedTime()){
            if (PhotovoltaicGeneratorBlockEntity.isEarlyMorningOrTwilight(menu.blockEntity.getLevel()) &&
                    menu.blockEntity.getLevel().isThundering()){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 204, 67, 14, 14, 256, 256);
            } else if (PhotovoltaicGeneratorBlockEntity.isEarlyMorningOrTwilight(menu.blockEntity.getLevel()) &&
                    menu.blockEntity.getLevel().isRaining()) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 190, 67, 14, 14, 256, 256);
            } else if (PhotovoltaicGeneratorBlockEntity.isEarlyMorningOrTwilight(menu.blockEntity.getLevel())) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 176, 67, 14, 14, 256, 256);
            } else if ((PhotovoltaicGeneratorBlockEntity.isMorningOrAfternoon(menu.blockEntity.getLevel()) ||
                    PhotovoltaicGeneratorBlockEntity.isNoon(menu.blockEntity.getLevel()))
                    && menu.blockEntity.getLevel().isThundering()){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 204, 53, 14, 14, 256, 256);
            } else if ((PhotovoltaicGeneratorBlockEntity.isMorningOrAfternoon(menu.blockEntity.getLevel()) ||
                    PhotovoltaicGeneratorBlockEntity.isNoon(menu.blockEntity.getLevel()))
                    && menu.blockEntity.getLevel().isRaining()){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 190, 53, 14, 14, 256, 256);
            } else if ((PhotovoltaicGeneratorBlockEntity.isMorningOrAfternoon(menu.blockEntity.getLevel()) ||
                    PhotovoltaicGeneratorBlockEntity.isNoon(menu.blockEntity.getLevel()))){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 176, 53, 14, 14, 256, 256);
            } else if (menu.blockEntity.getLevel().isThundering()) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 204, 81, 14, 14, 256, 256);
            } else if (menu.blockEntity.getLevel().isRaining()) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 190, 81, 14, 14, 256, 256);
            } else {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 54, 176, 81, 14, 14, 256, 256);
            }
        }
    }

    private void renderPowerLevel(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.getPower() != 0){
            int offset = 53 - menu.getScaledProgress();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 17, y + 15 + offset, 176, offset, 16, menu.getScaledProgress(), 256, 256);
        }
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    }
    public static class TipScreen extends Screen{
        private final Screen parent;
        private final BlockEntity blockEntity;
        protected TipScreen(Component title, Screen parent, BlockEntity blockEntity) {
            super(title);
            this.parent = parent;
            this.blockEntity = blockEntity;
        }
        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/photovoltaic_generator_gui.png");
        private final int imageWidth = 176;
        private final int imageHeight = 77;
        private int x;
        private int y;
        public static final String GREEN_TIP_1 = "moderndelight.tooltips.green_tip_1";
        public static final String GREEN_TIP_2 = "moderndelight.tooltips.green_tip_2";
        public static final String GREEN_TIP_3 = "moderndelight.tooltips.green_tip_3";
        public static final String YELLOW_TIP_1 = "moderndelight.tooltips.yellow_tip_1";
        public static final String YELLOW_TIP_2 = "moderndelight.tooltips.yellow_tip_2";
        public static final String YELLOW_TIP_3 = "moderndelight.tooltips.yellow_tip_3";

        @Override
        protected void init() {
            this.x = (this.width - this.imageWidth) / 2;
            this.y = (this.height - this.imageHeight) / 2;
        }
        @Override
        public boolean isPauseScreen() {
            return false;
        }
        @Override
        public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 166, imageWidth, imageHeight, 256, 256);
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15){
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x+161, y+5, 176, 171, 11, 11, 256, 256);
            }
            guiGraphics.text(font, Component.translatable(GREEN_TIP_1).getString(), x+19, y+6, 0xFFFFFFFF, true);
            guiGraphics.text(font, Component.translatable(GREEN_TIP_2).getString(), x+19, y+16, 0xFFFFFFFF, true);
            guiGraphics.text(font, Component.translatable(GREEN_TIP_3).getString(), x+19, y+26, 0xFFFFFFFF, true);
            guiGraphics.text(font, Component.translatable(YELLOW_TIP_1).getString(), x+19, y+38, 0xFFFFFFFF, true);
            guiGraphics.text(font, Component.translatable(YELLOW_TIP_2).getString(), x+19, y+48, 0xFFFFFFFF, true);
            guiGraphics.text(font, Component.translatable(YELLOW_TIP_3).getString(), x+19, y+58, 0xFFFFFFFF, true);
            super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15 && button == 0){
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                this.onClose();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        @Override
        public final void tick() {
            if (minecraft != null && minecraft.player != null){
                if (!this.minecraft.player.isAlive() && this.minecraft.player.isRemoved() && canUse()) {
                    this.minecraft.setScreen(null);
                }
            }
        }
        private boolean canUse(){
            if (minecraft != null && minecraft.player != null){
                BlockPos pos1 = minecraft.player.blockPosition();
                BlockPos pos2 = blockEntity.getBlockPos();
                double distance = Math.sqrt(Math.pow(pos2.getX()-pos1.getX(),2)+Math.pow(pos2.getY()-pos1.getY(),2)+Math.pow(pos2.getZ()-pos1.getZ(),2));
                return distance < 7 && !blockEntity.isRemoved();
            } else return false;
        }
        @Override
        public void onClose() {
            Objects.requireNonNull(minecraft).setScreen(parent);
        }
    }
}
