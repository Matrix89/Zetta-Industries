package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import com.bymarcin.zettaindustries.battery.BatteryStorage;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblock;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryControllerBlockEntity extends BatteryPartBlockEntity {
    private final BatteryStorage storage = new BatteryStorage(this::setChanged);
    private long tickBalance;
    private long lastTickBalance;
    private int tickCounter;
    private int cachedRedstoneSignal;

    public BatteryControllerBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_CONTROLLER.get(), pos, state, BatteryPartRole.CONTROLLER);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BatteryControllerBlockEntity controller) {
        BatteryMultiblock multiblock = BatteryMultiblockRegistry.get(level, pos);
        if (multiblock == null || !multiblock.isAssembled() || multiblock.controller() != controller) {
            return;
        }

        multiblock.serverTick(level, controller);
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
        int received = storage.receiveEnergy(Math.min(maxReceive, transferLimit), simulate);
        if (received > 0 && !simulate) {
            recordTickBalance(received);
        }
        return received;
    }

    public int extractEnergy(int maxExtract, int transferLimit, boolean simulate) {
        int extracted = storage.extractEnergy(Math.min(maxExtract, transferLimit), simulate);
        if (extracted > 0 && !simulate) {
            recordTickBalance(-extracted);
        }
        return extracted;
    }

    public long getTickBalance() {
        return tickBalance;
    }

    public long getLastTickBalance() {
        return lastTickBalance;
    }

    public int getRedstoneSignal() {
        return calculateRedstoneSignal();
    }

    public boolean shouldRunFourTickUpdate() {
        tickCounter = (tickCounter + 1) % 4;
        return tickCounter == 0;
    }

    public boolean updateCachedRedstoneSignal() {
        int signal = calculateRedstoneSignal();
        if (cachedRedstoneSignal == signal) {
            return false;
        }

        cachedRedstoneSignal = signal;
        setChanged();
        return true;
    }

    public void finishEnergyTick() {
        if (lastTickBalance == tickBalance && tickBalance == 0L) {
            return;
        }

        lastTickBalance = tickBalance;
        tickBalance = 0L;
        setChanged();
    }

    private void recordTickBalance(long amount) {
        tickBalance += amount;
        setChanged();
    }

    private int calculateRedstoneSignal() {
        long capacity = getCapacity();
        if (capacity <= 0L || getStoredEnergy() <= 0L) {
            return 0;
        }

        int signal = (int) Math.round((double) getStoredEnergy() / capacity * 15.0D);
        return Math.max(0, Math.min(15, signal));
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
