package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryConfig;
import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import com.bymarcin.zettaindustries.battery.BatteryElectrolytes;
import com.bymarcin.zettaindustries.battery.block.BatteryPowerTapBlock;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryPartCollection;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblock;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public class BatteryPowerTapBlockEntity extends BatteryPartBlockEntity {
    private static final String TAG_TRANSFER = "transfer";
    private static final String TAG_LABEL = "powertap_label";

    private final IEnergyStorage energyStorage = new PowerTapEnergyStorage();
    private int transferMax;
    private int transferCurrent;
    private String label = "";

    public BatteryPowerTapBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_POWER_TAP.get(), pos, state, BatteryPartRole.POWER_TAP);
    }

    public void pushEnergyToNeighbor(Level level) {
        if (!isAssembled() || acceptsEnergyIntoBattery(getBlockState())) {
            return;
        }

        IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, getBlockPos().above(), Direction.DOWN);
        if (neighbor == null) {
            return;
        }

        BatteryControllerBlockEntity controller = controller();
        if (controller == null) {
            return;
        }

        int offered = Math.min(transferCurrent, controller.getEnergyStoredForCapability());
        int transferred = neighbor.receiveEnergy(offered, false);
        if (transferred > 0) {
            controller.extractEnergy(transferred, transferred, false);
        }
    }

    public void recalculateTransferMax(Level level, BatteryPartCollection parts) {
        int transfer = 0;
        BlockPos checked = getBlockPos().below();
        while (parts.hasElectrode(checked)) {
            for (Direction direction : Direction.values()) {
                if (direction == Direction.UP) {
                    continue;
                }
                if (BatteryElectrolytes.getElectrolyteValue(level, checked.relative(direction)) > 0L) {
                    transfer = addTransfer(transfer, BatteryConfig.ELECTRODE_TRANSFER_RATE.get());
                }
            }
            checked = checked.below();
        }

        transferMax = transfer;
        setTransfer(transferCurrent);
    }

    public int getTransferMax() {
        return transferMax;
    }

    public int getTransferCurrent() {
        return transferCurrent;
    }

    public void setTransfer(int transfer) {
        int clampedTransfer = Math.max(0, Math.min(transfer, transferMax));
        if (transferCurrent == clampedTransfer) {
            return;
        }

        transferCurrent = clampedTransfer;
        setChanged();
    }

    public void setInputMode() {
        setMode(BatteryPowerTapBlock.INPUT);
    }

    public void setOutputMode() {
        setMode(BatteryPowerTapBlock.OUTPUT);
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        if (this.label.equals(label)) {
            return;
        }

        this.label = label;
        setChanged();
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return controller() == null ? null : energyStorage;
    }

    @Override
    public void setAssembled(boolean assembled) {
        boolean wasAssembled = isAssembled();
        super.setAssembled(assembled);
        if (wasAssembled != assembled) {
            invalidateCapabilities();
        }
    }

    private boolean acceptsEnergyIntoBattery(BlockState state) {
        return state.getValue(BatteryPowerTapBlock.IO) == BatteryPowerTapBlock.INPUT;
    }

    private void setMode(int mode) {
        if (level == null || getBlockState().getValue(BatteryPowerTapBlock.IO) == mode) {
            return;
        }

        level.setBlock(getBlockPos(), getBlockState().setValue(BatteryPowerTapBlock.IO, mode), Block.UPDATE_CLIENTS);
        invalidateCapabilities();
        setChanged();
    }

    @Nullable
    private BatteryControllerBlockEntity controller() {
        if (level == null) {
            return null;
        }
        BatteryMultiblock multiblock = BatteryMultiblockRegistry.get(level, getBlockPos());
        return multiblock == null || !multiblock.isAssembled() ? null : multiblock.controller();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        transferCurrent = Math.max(0, tag.getInt(TAG_TRANSFER));
        label = tag.contains(TAG_LABEL) ? tag.getString(TAG_LABEL) : "";
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_TRANSFER, transferCurrent);
        tag.putString(TAG_LABEL, label);
    }

    private static int addTransfer(int transfer, int addedTransfer) {
        long total = (long) transfer + addedTransfer;
        return total >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) total;
    }

    private final class PowerTapEnergyStorage implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            BatteryControllerBlockEntity controller = controller();
            if (controller == null || !acceptsEnergyIntoBattery(getBlockState())) {
                return 0;
            }
            int received = controller.receiveEnergy(toReceive, transferCurrent, simulate);
            return received;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            BatteryControllerBlockEntity controller = controller();
            if (controller == null || acceptsEnergyIntoBattery(getBlockState())) {
                return 0;
            }
            int extracted = controller.extractEnergy(toExtract, transferCurrent, simulate);
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            BatteryControllerBlockEntity controller = controller();
            return controller == null ? 0 : controller.getEnergyStoredForCapability();
        }

        @Override
        public int getMaxEnergyStored() {
            BatteryControllerBlockEntity controller = controller();
            return controller == null ? 0 : controller.getMaxEnergyStoredForCapability();
        }

        @Override
        public boolean canExtract() {
            return !acceptsEnergyIntoBattery(getBlockState());
        }

        @Override
        public boolean canReceive() {
            return acceptsEnergyIntoBattery(getBlockState());
        }
    }
}
