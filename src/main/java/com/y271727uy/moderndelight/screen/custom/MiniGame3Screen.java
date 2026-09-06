package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MiniGame3Screen extends Screen {
    public MiniGame3Screen(Component title, Screen parent, ElectriciansDeskBlockEntity blockEntity, int goal) {
        super(title);
    }
}
