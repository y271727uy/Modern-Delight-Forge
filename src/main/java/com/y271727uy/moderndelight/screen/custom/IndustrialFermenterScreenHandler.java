package com.y271727uy.moderndelight.screen.custom;

import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.screen.ModScreenHandlers;
import com.y271727uy.moderndelight.screen.util.OnlyExtractSlot;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class IndustrialFermenterScreenHandler extends AbstractContainerMenu {
    private final Container inventory;
    public final IndustrialFermenterBlockEntity blockEntity;
    private final ContainerData propertyDelegate;

    public IndustrialFermenterScreenHandler(int syncId, Inventory inventory, FriendlyByteBuf buf) {
        this(syncId, inventory, inventory.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(12));
    }

    public IndustrialFermenterScreenHandler(int syncId, Inventory playerInventory, BlockEntity blockEntity, ContainerData data) {
        super(ModScreenHandlers.INDUSTRIAL_FERMENTER_SCREEN_HANDLER.get(), syncId);
        checkContainerSize((Container) blockEntity, 7);
        this.inventory = (Container) blockEntity;
        this.blockEntity = (IndustrialFermenterBlockEntity) blockEntity;
        this.propertyDelegate = data;
        this.inventory.startOpen(playerInventory.player);
        addDataSlots(data);

        this.addSlot(new Slot(inventory, 0, 61, 25));
        this.addSlot(new Slot(inventory, 1, 79, 25));
        this.addSlot(new Slot(inventory, 2, 61, 43));
        this.addSlot(new Slot(inventory, 3, 79, 43));
        this.addSlot(new OnlyExtractSlot(inventory, 4, 99, 53));
        this.addSlot(new Slot(inventory, 5, 148, 22));
        this.addSlot(new Slot(inventory, 6, 148, 53));

        addPlayerHotbar(playerInventory);
        addPlayerInventory(playerInventory);
    }

    public int getScaledProgress() {
        int progress = this.propertyDelegate.get(0);
        int maxProgress = this.propertyDelegate.get(1);
        int progressArrowSize = 34;
        return maxProgress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getTemperatureFix() {
        return this.propertyDelegate.get(3);
    }

    public int getTemperature() {
        return this.propertyDelegate.get(2) + this.propertyDelegate.get(3);
    }

    public boolean isPowered() {
        return this.propertyDelegate.get(4) != 0;
    }

    public int getEfficiency() {
        return this.propertyDelegate.get(5);
    }

    public int getCFUs(BacteriaType bacteriaType) {
        return this.propertyDelegate.get(7 + bacteriaType.getRawID()) * 10;
    }

    public int getLightLevel() {
        return this.propertyDelegate.get(6);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();
            if (invSlot < this.inventory.getContainerSize()) {
                if (!this.moveItemStackTo(originalStack, this.inventory.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (originalStack.getItem() instanceof BucketItem || originalStack.is(Items.MILK_BUCKET)) {
                if (!this.moveItemStackTo(originalStack, 5, 6, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(originalStack, 0, 4, false)) {
                return ItemStack.EMPTY;
            }
            if (originalStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    @Override
    public boolean stillValid(Player player) {
        BlockPos pos = blockEntity.getBlockPos();
        return !blockEntity.isRemoved() && player.position().closerThan(Vec3.atCenterOf(pos), 8.0);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
