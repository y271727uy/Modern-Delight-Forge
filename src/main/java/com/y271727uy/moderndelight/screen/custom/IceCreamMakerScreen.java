package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.util.enums.CreamFlavor;
import net.minecraft.client.Minecraft;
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

    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    boolean b1;
    boolean b2;
    boolean b3;


    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }
}
