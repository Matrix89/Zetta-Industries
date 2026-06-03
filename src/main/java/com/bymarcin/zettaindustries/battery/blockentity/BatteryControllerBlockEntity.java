package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import com.bymarcin.zettaindustries.battery.BatteryStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryControllerBlockEntity extends BatteryPartBlockEntity {
    private final BatteryStorage storage = new BatteryStorage(this::setChanged);

    public BatteryControllerBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_CONTROLLER.get(), pos, state, BatteryPartRole.CONTROLLER);
    }

    public long getCapacity() {
        return storage.getCapacityLong();
    }

    public void setCapacity(long capacity) {
        storage.setCapacity(capacity);
    }

    public long getStoredEnergy() {
        return storage.getStoredLong();
    }

    public void setStoredEnergy(long storedEnergy) {
        storage.setEnergyStored(storedEnergy);
    }

    public void modifyEnergyStored(long amount) {
        storage.modifyEnergyStored(amount);
    }

    public int receiveEnergy(int maxReceive, int transferLimit, boolean simulate) {
        return storage.receiveEnergy(Math.min(maxReceive, transferLimit), simulate);
    }

    public int extractEnergy(int maxExtract, int transferLimit, boolean simulate) {
        return storage.extractEnergy(Math.min(maxExtract, transferLimit), simulate);
    }

    public int getEnergyStoredForCapability() {
        return storage.getEnergyStored();
    }

    public int getMaxEnergyStoredForCapability() {
        return storage.getMaxEnergyStored();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storage.readFromTag(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        storage.writeToTag(tag);
    }
}
