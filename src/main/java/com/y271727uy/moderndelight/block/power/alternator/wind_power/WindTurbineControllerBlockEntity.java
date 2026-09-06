package com.y271727uy.moderndelight.block.power.alternator.wind_power;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.util.block_util.power_util.ACGenerateAble;
import com.y271727uy.moderndelight.screen.custom.WindTurbineControllerScreenHandler;
import com.y271727uy.moderndelight.util.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class WindTurbineControllerBlockEntity extends BlockEntity implements MenuProvider, ACGenerateAble {
    public WindTurbineControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIND_TURBINE_CONTROLLER_BLOCK_ENTITY.get(), pos, state);
        this.propertyDelegate = new ContainerData() {
            public int get(int index) {
                return switch (index){
                    case 0 -> WindTurbineControllerBlockEntity.this.isWorking;
                    case 1 -> WindTurbineControllerBlockEntity.this.getBlockPos().getY();
                    case 2 -> WindTurbineControllerBlockEntity.this.efficiency;
                    default -> 0;
                };
            }

            public void set(int index, int value) {
                switch (index){
                    case 0 -> WindTurbineControllerBlockEntity.this.isWorking = value;
                    case 2 -> WindTurbineControllerBlockEntity.this.efficiency = value;
                }
            }

            public int getCount() {
                return 3;
            }
        };
    }
    
    protected final ContainerData propertyDelegate;
    private int isWorking = 0;
    private int efficiency = 0;
    private BlockPos facingBlock = getBlockPos();
    
    public long getEfficiency() {
        return efficiency;
    }

    public void tick(Level world, BlockPos pos, BlockState state) {
        if (world.isClientSide){
            return;
        }
        switch (state.getValue(WindTurbineControllerBlock.FACING)){
            case EAST -> facingBlock = pos.east();
            case SOUTH -> facingBlock = pos.south();
            case WEST -> facingBlock = pos.west();
            case NORTH -> facingBlock = pos.north();
        }
        if (world.getBlockEntity(facingBlock) instanceof FanBladeBlockEntity){
            if (world.getBlockState(facingBlock).getValue(FanBladeBlock.FACING) == state.getValue(WindTurbineControllerBlock.FACING)){
                this.isWorking = 1;
                if (world.isThundering()){
                    this.efficiency = (int) Math.max(getMultiplier()*pos.getY() / 3, 3);
                } else if (world.isRaining()){
                    this.efficiency = (int) Math.max(getMultiplier()*pos.getY() / 4, 2);
                } else {
                    this.efficiency = (int) Math.max(getMultiplier()*pos.getY() / 5, 1);
                }
                return;
            }
        }
        this.isWorking = 0;
        this.efficiency = 0;
    }
    
    protected void saveAdditional(net.minecraft.nbt.CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putInt("wind_turbine_controller.isWorking", this.isWorking);
        nbt.putInt("wind_turbine_controller.efficiency", this.efficiency);
    }

    protected void loadAdditional(net.minecraft.nbt.CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.isWorking = nbt.getInt("wind_turbine_controller.isWorking");
        this.efficiency = nbt.getInt("wind_turbine_controller.efficiency");
    }

    public Component getDisplayName() {
        return ModBlocks.WIND_TURBINE_CONTROLLER.get().getName();
    }

    @Nullable
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new WindTurbineControllerScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }
    
    public static float getMultiplier(){
        try {
            float value = (float) ModConfig.getWindTurbineMultiplier();
            if (value > 0){
                return value;
            } else return 3.0f;
        } catch (Throwable e){
            return 3.0f;
        }
    }
}
