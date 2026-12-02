package com.y271727uy.moderndelight.block.power.batteries;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.util.energy.ModEnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BatteryBlockEntity extends BlockEntity {

    public BatteryBlockEntity(BlockPos pos, BlockState state, long maxPower) {
        super(ModBlockEntities.BATTERY_BLOCK_ENTITY.get(), pos, state);
        this.energyStorage = new ModEnergyStorage(toEnergy(maxPower), 1000, 1000, this::setChanged);
    }
    
    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, getMaxPowerFromState(state));
    }
    
    public final ModEnergyStorage energyStorage;

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("battery.maxPower", getMaxPowerFromState(getBlockState()));
        output.putLong("battery.power", this.energyStorage.getEnergyStored() / 10L);
        output.putInt("battery.energy", this.energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        int energy = input.getInt("battery.energy")
                .orElseGet(() -> (int) Math.min(Integer.MAX_VALUE, input.getLongOr("battery.power", 0L) * 10L));
        this.energyStorage.setEnergyStored(energy);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public void tick(Level world, BlockPos pos) {
        if (!world.isClientSide()){
            return;
        }
        AbstractBatteryBlock self = (AbstractBatteryBlock) world.getBlockState(pos).getBlock();
        int maxEnergy = toEnergy(self.getMaxPower());
        if (energyStorage.getEnergyStored() > maxEnergy){
            energyStorage.setEnergyStored(maxEnergy);
        }
    }


    public void setRemoved() {
        super.setRemoved();
    }

    private static long getMaxPowerFromState(BlockState state) {
        if (state.getBlock() instanceof AbstractBatteryBlock batteryBlock) {
            return batteryBlock.getMaxPower();
        }
        return 5000L;
    }

    private static int toEnergy(long power) {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, power * 10L));
    }


}
