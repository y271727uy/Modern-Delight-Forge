package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Objects;

@OnlyIn(Dist.CLIENT)
public class PhotovoltaicGeneratorScreen extends AbstractContainerScreen<PhotovoltaicGeneratorScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/photovoltaic_generator_gui.png");
    public PhotovoltaicGeneratorScreen(PhotovoltaicGeneratorScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b;


    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }



    public static class TipScreen extends Screen{
        private final Screen parent;
        private final net.minecraft.world.level.block.entity.BlockEntity blockEntity;
        protected TipScreen(Component title, Screen parent, net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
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

        protected void init() {
            this.x = (this.width - this.imageWidth) / 2;
            this.y = (this.height - this.imageHeight) / 2;
        }
        public boolean isPauseScreen() {
            return false;
        }

    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }
    }
}
