package com.bymarcin.zettaindustries.battery;

import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BatteryStorage implements IEnergyStorage {
    public static final String TAG_CAPACITY = "Electrolyte";
    public static final String TAG_STORED_ENERGY = "Energy";

    private final Runnable changeListener;
    private long energy;
    private long capacity;
    private int maxReceive;
    private int maxExtract;

    public BatteryStorage() {
        this(() -> {});
    }

    public BatteryStorage(Runnable changeListener) {
        this.changeListener = changeListener;
        this.maxReceive = Integer.MAX_VALUE;
        this.maxExtract = Integer.MAX_VALUE;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        int received = clampToInt(Math.min(Math.min((long) Math.max(0, toReceive), maxReceive), capacity - energy));
        if (received > 0 && !simulate) {
            setEnergyStored(energy + received);
        }
        return received;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        int extracted = clampToInt(Math.min(Math.min((long) Math.max(0, toExtract), maxExtract), energy));
        if (extracted > 0 && !simulate) {
            setEnergyStored(energy - extracted);
        }
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return clampToInt(energy);
    }

    @Override
    public int getMaxEnergyStored() {
        return clampToInt(capacity);
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }

    public long getStoredLong() {
        return energy;
    }

    public long getCapacityLong() {
        return capacity;
    }

    public int getMaxReceive() {
        return maxReceive;
    }

    public void setMaxReceive(int maxReceive) {
        int clampedMaxReceive = Math.max(0, maxReceive);
        if (this.maxReceive == clampedMaxReceive) {
            return;
        }
        this.maxReceive = clampedMaxReceive;
        changeListener.run();
    }

    public int getMaxExtract() {
        return maxExtract;
    }

    public void setMaxExtract(int maxExtract) {
        int clampedMaxExtract = Math.max(0, maxExtract);
        if (this.maxExtract == clampedMaxExtract) {
            return;
        }
        this.maxExtract = clampedMaxExtract;
        changeListener.run();
    }

    public void setEnergyStored(long energy) {
        long clampedEnergy = Math.max(0L, Math.min(energy, capacity));
        if (this.energy == clampedEnergy) {
            return;
        }
        this.energy = clampedEnergy;
        changeListener.run();
    }

    public void setCapacity(long capacity) {
        long clampedCapacity = Math.max(0L, capacity);
        long clampedEnergy = Math.min(energy, clampedCapacity);
        if (this.capacity == clampedCapacity && this.energy == clampedEnergy) {
            return;
        }
        this.capacity = clampedCapacity;
        this.energy = clampedEnergy;
        changeListener.run();
    }

    public void modifyEnergyStored(long amount) {
        if (amount > 0L && energy > Long.MAX_VALUE - amount) {
            setEnergyStored(Long.MAX_VALUE);
        } else if (amount < 0L && energy < Long.MIN_VALUE - amount) {
            setEnergyStored(0L);
        } else {
            setEnergyStored(energy + amount);
        }
    }

    public void writeToTag(CompoundTag tag) {
        tag.putLong(TAG_CAPACITY, capacity);
        tag.putLong(TAG_STORED_ENERGY, energy);
    }

    public void readFromTag(CompoundTag tag) {
        capacity = Math.max(0L, tag.getLong(TAG_CAPACITY));
        energy = Math.max(0L, Math.min(tag.getLong(TAG_STORED_ENERGY), capacity));
    }

    private static int clampToInt(long value) {
        if (value <= 0L) {
            return 0;
        }
        return value >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }
}
