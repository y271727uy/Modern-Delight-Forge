package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.recipe.custom.CuisineRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import org.apache.commons.compress.utils.Lists;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class CuisineTableScreen extends AbstractContainerScreen<CuisineTableScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/cuisine_table_gui.png");
    private int selectedRecipe;
    private List<CuisineRecipe> availableRecipes;
    private int index;
    private int totalPage;
    private boolean prePageBtn;
    private boolean nextPageBtn;
    public CuisineTableScreen(CuisineTableScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        this.selectedRecipe = -1;
        this.index = 0;
        this.totalPage = 0;
        this.prePageBtn = false;
        this.nextPageBtn = false;
        this.availableRecipes = Lists.newArrayList();
    }
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }
    public boolean hasRecipe(){
        SimpleContainer tempINV = new SimpleContainer(2);
        for (int i=0;i<tempINV.getContainerSize();i++){
            tempINV.setItem(i,menu.blockEntity.getItem(i));
        }
        Optional<CuisineRecipe> match = Objects.requireNonNull(menu.blockEntity.getLevel()).getServer().getRecipeManager()
                .getRecipeFor(CuisineRecipe.Type.INSTANCE, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(tempINV), menu.blockEntity.getLevel()).map(net.minecraft.world.item.crafting.RecipeHolder::value);
        if (match.isPresent()){
            this.availableRecipes = new java.util.ArrayList<>();
            return true;
        } else return false;
    }
    public int getSelectedRecipe(){
        return this.selectedRecipe;
    }
    public List<CuisineRecipe> getAvailableRecipes(){
        return availableRecipes;
    }
    public int getAvailableRecipeCounts(){
        return availableRecipes.size();
    }
    public void resetAll() {
        this.availableRecipes.clear();
        this.selectedRecipe = -1;
        this.nextPageBtn = false;
        this.prePageBtn = false;
        this.index = 0;
        this.totalPage = 0;
        menu.populateResult(ItemStack.EMPTY);
    }
    private boolean isInBounds(int id){
        return id < this.getAvailableRecipes().size() && id >= 0;
    }
    private void popRes(){
        if (this.getSelectedRecipe() >= 0){
            if (isInBounds(this.getSelectedRecipe() + 8 * index)){
                menu.populateResult(this.getAvailableRecipes().get(this.getSelectedRecipe() + 8 * index).getResultItem(menu.blockEntity.getLevel().registryAccess()).copy());
            } else {
                resetAll();
            }
        } else {
            menu.populateResult(ItemStack.EMPTY);
        }
    }
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }

    public void onClose() {
        int[] array = new int[1];
        array[0] = 1;
        ChangeBlockEntityDataC2SPacket.send(menu.blockEntity.getBlockPos(), array);
        super.onClose();
    }
}
