package com.y271727uy.moderndelight.block.kitchenware;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import com.y271727uy.moderndelight.screen.custom.CuisineTableScreenHandler;
import net.minecraft.world.Container;

public class CuisineTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final String CUISINE_TABLE_NAME = "display_name.moderndelight.cuisine_table_name";
    private boolean canOpen = true;
    private final NonNullList<ItemStack> inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    public CuisineTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUISINE_TABLE_BLOCK_ENTITY.get(), pos, state);
    }

    public int getContainerSize() {
        return inventory.size();
    }

    public boolean isEmpty() {
        for(ItemStack stack : inventory) if(!stack.isEmpty()) return false;
        return true;
    }

    public ItemStack getItem(int slot) {
        return inventory.get(slot);
    }

    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(inventory, slot, amount);
        if (!stack.isEmpty()) {
            setChanged();
        }
        return stack;
    }

    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(inventory, slot);
    }

    public void setItem(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        setChanged();
    }

    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    public void clearContent() {
        inventory.clear();
        setChanged();
    }

    @SuppressWarnings("unused")
    public boolean canOpen() {
        return canOpen;
    }

    public void setCanOpen(boolean canOpen) {
        this.canOpen = canOpen;
        setChanged();
    }

    public NonNullList<ItemStack> getItems() {
        return inventory;
    }

    public Component getDisplayName() {
        return Component.translatable(CUISINE_TABLE_NAME);
    }

    @Nullable
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new CuisineTableScreenHandler(syncId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        ContainerHelper.saveAllItems(nbt, inventory, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.inventory.clear();
        ContainerHelper.loadAllItems(nbt, inventory, registries);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
