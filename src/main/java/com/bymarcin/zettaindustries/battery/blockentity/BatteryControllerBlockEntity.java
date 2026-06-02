package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryControllerBlockEntity extends BatteryPartBlockEntity {
    private static final String TAG_CAPACITY = "Electrolyte";
    private static final String TAG_STORED_ENERGY = "Energy";

    private long capacity;
    private long storedEnergy;

    public BatteryControllerBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_CONTROLLER.get(), pos, state, BatteryPartRole.CONTROLLER);
    }

    public long getCapacity() {
        return capacity;
    }

    public void setCapacity(long capacity) {
        long clampedCapacity = Math.max(0L, capacity);
        long clampedEnergy = Math.min(storedEnergy, clampedCapacity);
        if (this.capacity == clampedCapacity && this.storedEnergy == clampedEnergy) {
            return;
        }

        this.capacity = clampedCapacity;
        this.storedEnergy = clampedEnergy;
        setChanged();
    }

    public long getStoredEnergy() {
        return storedEnergy;
    }

    public void setStoredEnergy(long storedEnergy) {
        long clampedEnergy = Math.max(0L, Math.min(storedEnergy, capacity));
        if (this.storedEnergy == clampedEnergy) {
            return;
        }

        this.storedEnergy = clampedEnergy;
        setChanged();
    }

    public int receiveEnergy(int maxReceive, int transferLimit, boolean simulate) {
        int received = clampToInt(Math.min(Math.min(maxReceive, transferLimit), capacity - storedEnergy));
        if (received > 0 && !simulate) {
            setStoredEnergy(storedEnergy + received);
        }
        return received;
    }

    public int extractEnergy(int maxExtract, int transferLimit, boolean simulate) {
        int extracted = clampToInt(Math.min(Math.min(maxExtract, transferLimit), storedEnergy));
        if (extracted > 0 && !simulate) {
            setStoredEnergy(storedEnergy - extracted);
        }
        return extracted;
    }

    public int getEnergyStoredForCapability() {
        return clampToInt(storedEnergy);
    }

    public int getMaxEnergyStoredForCapability() {
        return clampToInt(capacity);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.capacity = Math.max(0L, tag.getLong(TAG_CAPACITY));
        this.storedEnergy = Math.max(0L, Math.min(tag.getLong(TAG_STORED_ENERGY), capacity));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong(TAG_CAPACITY, capacity);
        tag.putLong(TAG_STORED_ENERGY, storedEnergy);
    }

    private static int clampToInt(long value) {
        if (value <= 0L) {
            return 0;
        }
        return value >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }
}
