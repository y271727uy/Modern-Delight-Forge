package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ACDCConverterScreen extends AbstractContainerScreen<ACDCConverterScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/acdcc_gui.png");
    public ACDCConverterScreen(ACDCConverterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }
    public static final String SPEED_TIP = "tooltips.moderndelight.acdcc.speed_tip";
    public static final String PUT_BATTERY_TIP = "tooltips.moderndelight.acdcc.put_battery_tip";
    public static final String AC2DC = "tooltips.moderndelight.acdcc.ac2dc";
    public static final String DC2AC = "tooltips.moderndelight.acdcc.dc2ac";

    boolean bool1;
    boolean bool2;
    boolean bool3;
    boolean bool4;

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }




}
