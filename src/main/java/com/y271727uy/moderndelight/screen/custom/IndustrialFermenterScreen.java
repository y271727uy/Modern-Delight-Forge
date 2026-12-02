package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.screen.util.FluidStackRenderer;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

public class IndustrialFermenterScreen extends AbstractContainerScreen<IndustrialFermenterScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/industrial_fermenter_gui.png");
    private FluidStackRenderer fluidStackRenderer;
    private boolean doRenderFluidTooltip;

    public IndustrialFermenterScreen(IndustrialFermenterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        fluidStackRenderer = new FluidStackRenderer(IndustrialFermenterBlockEntity.MAX_FLUID_LEVEL, 18, 47);
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        fluidStackRenderer.drawFluid(context, menu.blockEntity.getFluidStackCopy(), x + 119, y + 22, 18, 47);
        doRenderFluidTooltip = mouseX >= x + 118 && mouseX <= x + 137 && mouseY >= y + 21 && mouseY <= y + 69;
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 161, y + 5, 245, 0, 11, 11, 256, 256);
        } else if (mouseX >= x + 150 && mouseX <= x + 160 && mouseY >= y + 5 && mouseY <= y + 15) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 150, y + 5, 234, 0, 11, 11, 256, 256);
        }
        context.text(font, String.valueOf(menu.getTemperature()), x + 27, y + 44, 0xFFFFFFFF, true);
        context.text(font, menu.getEfficiency() + "%", x + 27, y + 28, 0xFFFFFFFF, true);
        if (menu.blockEntity.getLevel() != null) {
            context.text(font, String.valueOf(menu.getLightLevel()), x + 100, y + 40, 0xFFFFFFFF, true);
        }
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 61, y + 62, 176, 12, menu.getScaledProgress(), 5, 256, 256);
        boolean isOnReduceButton = mouseX >= x + 29 && mouseX <= x + 39 && mouseY >= y + 56 && mouseY <= y + 66;
        boolean isOnAddButton = mouseX >= x + 40 && mouseX <= x + 50 && mouseY >= y + 56 && mouseY <= y + 66;
        if (menu.isPowered()) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 4, y + 4, 176, 0, 25, 12, 256, 256);
        }
        if (menu.getTemperatureFix() > -30 && menu.isPowered()) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 29, y + 56, 0, isOnReduceButton ? 177 : 166, 11, 11, 256, 256);
        }
        if (menu.getTemperatureFix() < 30 && menu.isPowered()) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 40, y + 56, 10, isOnAddButton ? 177 : 166, 11, 11, 256, 256);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        boolean isOnReduceButton = mouseX >= x + 29 && mouseX <= x + 39 && mouseY >= y + 56 && mouseY <= y + 66;
        boolean isOnAddButton = mouseX >= x + 40 && mouseX <= x + 50 && mouseY >= y + 56 && mouseY <= y + 66;
        boolean isOnCFUButton = mouseX >= x + 150 && mouseX <= x + 160 && mouseY >= y + 5 && mouseY <= y + 15;
        if (button == 0) {
            if (menu.getTemperatureFix() > -30 && menu.isPowered() && isOnReduceButton) {
                ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), new int[]{2});
                click();
                return true;
            } else if (menu.getTemperatureFix() < 30 && menu.isPowered() && isOnAddButton) {
                ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), new int[]{3});
                click();
                return true;
            } else if (isOnCFUButton) {
                Minecraft.getInstance().setScreen(new CFUScreen(ModBlocks.INDUSTRIAL_FERMENTER.get().getName(), this, menu.blockEntity));
                click();
                return true;
            }
        }
        if (button == 1 && doRenderFluidTooltip && net.minecraft.client.Minecraft.getInstance().hasShiftDown()) {
            ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), new int[]{4});
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_EMPTY, 1.0F));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor context, int x, int y) {
        if (doRenderFluidTooltip) {
            if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) {
                context.setTooltipForNextFrame(font, Component.translatable(TextUtil.FERMENTATION_SHIFT).withStyle(ChatFormatting.RED), x, y);
            } else {
                context.setTooltipForNextFrame(font, fluidStackRenderer.getTooltip(menu.blockEntity.getFluidStackCopy()), Optional.empty(), x, y);
            }
        }
        super.extractTooltip(context, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        // Not in removed(): that also fires when switching to the CFU overlay.
        ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), new int[]{1});
        super.onClose();
    }

    /** Read-only overlay listing the culture counts. */
    public class CFUScreen extends Screen {
        private final IndustrialFermenterScreen parent;
        private final BlockEntity blockEntity;
        private final int backgroundWidth = 176;
        private final int backgroundHeight = 90;
        private int x;
        private int y;

        protected CFUScreen(Component title, IndustrialFermenterScreen parent, BlockEntity blockEntity) {
            super(title);
            this.parent = parent;
            this.blockEntity = blockEntity;
        }

        @Override
        protected void init() {
            this.x = (this.width - this.backgroundWidth) / 2;
            this.y = (this.height - this.backgroundHeight) / 2;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
            context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 63, 166, backgroundWidth, backgroundHeight, 256, 256);
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15) {
                context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 161, y + 5, 239, 171, 11, 11, 256, 256);
            }
            for (BacteriaType bacteriaType : BacteriaType.values()) {
                context.text(font, Component.translatable(bacteriaType.getTranslationKey())
                                .append(Component.literal(": " + menu.getCFUs(bacteriaType) + " CFU")), x + 9, y + 9 + (bacteriaType.getRawID() * 16), 0xFFFFFFFF, true);
            }
            super.extractRenderState(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15 && button == 0) {
                click();
                this.onClose();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        @Override
        public void tick() {
            if (minecraft != null && minecraft.player != null
                    && (!minecraft.player.isAlive() || blockEntity.isRemoved()
                    || !minecraft.player.position().closerThan(blockEntity.getBlockPos().getCenter(), 7.0))) {
                minecraft.setScreen(null);
            }
        }

        @Override
        public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key();
        int scanCode = event.scancode();
        int modifiers = event.modifiers();
            if (minecraft != null && minecraft.options.keyInventory.matches(event)) {
                this.onClose();
                return true;
            }
            return super.keyPressed(event);
        }

        @Override
        public void onClose() {
            if (minecraft != null) {
                minecraft.setScreen(parent);
            }
        }
    }
}
