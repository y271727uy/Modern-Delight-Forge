package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.networking.packet.UpdateInventoryC2SPacket;
import com.y271727uy.moderndelight.recipe.custom.AssemblyRecipe;
import com.y271727uy.moderndelight.util.MiscUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;

import java.util.Objects;
import java.util.Optional;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ElectriciansDeskScreen extends AbstractContainerScreen<ElectriciansDeskScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/electricians_desk_gui.png");
    public ElectriciansDeskScreen(ElectriciansDeskScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }
    private ItemStack outputItem;
    private int miniGmeType = 0;
    private int goal = 0;
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    public boolean hasRecipe(){
        SimpleContainer tempINV = new SimpleContainer(6);
        for (int i=0;i<tempINV.getContainerSize();i++){
            tempINV.setItem(i,menu.blockEntity.getItem(i));
        }
        Optional<AssemblyRecipe> match = Objects.requireNonNull(menu.blockEntity.getLevel()).getServer().getRecipeManager()
                .getRecipeFor(AssemblyRecipe.Type.INSTANCE, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(tempINV), menu.blockEntity.getLevel()).map(net.minecraft.world.item.crafting.RecipeHolder::value);
        if (match.isPresent()){
            this.outputItem = new ItemStack(match.get().getOutput().getItem(),
                    match.get().getOutput().getCount());
            this.miniGmeType = match.get().getMiniGameType();
            this.goal = match.get().getGoal();
            return true;
        } else {
            this.outputItem = ItemStack.EMPTY;
            this.miniGmeType = 0;
            this.goal = 0;
            return false;
        }
    }
    private boolean hasPaperAndInk(){
        return menu.blockEntity.getItem(6).is(Items.PAPER) &&
                MiscUtil.isInk(menu.blockEntity.getItem(7).getItem());
    }
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }
}
