package com.y271727uy.moderndelight.screen.custom;

import com.mojang.blaze3d.systems.RenderSystem;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.screen.util.FluidStackRenderer;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

public class IndustrialFermenterScreen extends AbstractContainerScreen<IndustrialFermenterScreenHandler> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ModernDelightMain.MOD_ID,
            "textures/gui/industrial_fermenter_gui.png");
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
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        fluidStackRenderer.drawFluid(context, menu.blockEntity.getFluidStackCopy(), x + 119, y + 22, 18, 47);
        doRenderFluidTooltip = mouseX >= x + 118 && mouseX <= x + 137 && mouseY >= y + 21 && mouseY <= y + 69;
        if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15) {
            context.blit(TEXTURE, x + 161, y + 5, 245, 0, 11, 11);
        } else if (mouseX >= x + 150 && mouseX <= x + 160 && mouseY >= y + 5 && mouseY <= y + 15) {
            context.blit(TEXTURE, x + 150, y + 5, 234, 0, 11, 11);
        }
        context.drawString(font, String.valueOf(menu.getTemperature()), x + 27, y + 44, 0xffffff, true);
        context.drawString(font, menu.getEfficiency() + "%", x + 27, y + 28, 0xffffff, true);
        if (menu.blockEntity.getLevel() != null) {
            context.drawString(font, String.valueOf(menu.getLightLevel()), x + 100, y + 40, 0xffffff, true);
        }
        context.blit(TEXTURE, x + 61, y + 62, 176, 12, menu.getScaledProgress(), 5);
        boolean isOnReduceButton = mouseX >= x + 29 && mouseX <= x + 39 && mouseY >= y + 56 && mouseY <= y + 66;
        boolean isOnAddButton = mouseX >= x + 40 && mouseX <= x + 50 && mouseY >= y + 56 && mouseY <= y + 66;
        if (menu.isPowered()) {
            context.blit(TEXTURE, x + 4, y + 4, 176, 0, 25, 12);
        }
        if (menu.getTemperatureFix() > -30 && menu.isPowered()) {
            context.blit(TEXTURE, x + 29, y + 56, 0, isOnReduceButton ? 177 : 166, 11, 11);
        }
        if (menu.getTemperatureFix() < 30 && menu.isPowered()) {
            context.blit(TEXTURE, x + 40, y + 56, 10, isOnAddButton ? 177 : 166, 11, 11);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
        if (button == 1 && doRenderFluidTooltip && hasShiftDown()) {
            ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), new int[]{4});
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BUCKET_EMPTY, 1.0F));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderTooltip(GuiGraphics context, int x, int y) {
        if (doRenderFluidTooltip) {
            if (hasShiftDown()) {
                context.renderTooltip(font, Component.translatable(TextUtil.FERMENTATION_SHIFT).withStyle(ChatFormatting.RED), x, y);
            } else {
                context.renderTooltip(font, fluidStackRenderer.getTooltip(menu.blockEntity.getFluidStackCopy()), Optional.empty(), x, y);
            }
        }
        super.renderTooltip(context, x, y);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        renderTooltip(context, mouseX, mouseY);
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
        public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            context.blit(TEXTURE, x, y, 63, 166, backgroundWidth, backgroundHeight);
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15) {
                context.blit(TEXTURE, x + 161, y + 5, 239, 171, 11, 11);
            }
            for (BacteriaType bacteriaType : BacteriaType.values()) {
                context.drawString(font, Component.translatable(bacteriaType.getTranslationKey())
                                .append(Component.literal(": " + menu.getCFUs(bacteriaType) + " CFU")),
                        x + 9, y + 9 + (bacteriaType.getRawID() * 16), 0xffffff, true);
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (mouseX >= x + 161 && mouseX <= x + 171 && mouseY >= y + 5 && mouseY <= y + 15 && button == 0) {
                click();
                this.onClose();
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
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
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (minecraft != null && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
                this.onClose();
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void onClose() {
            if (minecraft != null) {
                minecraft.setScreen(parent);
            }
        }
    }
}
