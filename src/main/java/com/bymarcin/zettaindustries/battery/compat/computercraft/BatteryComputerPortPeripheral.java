package com.bymarcin.zettaindustries.battery.compat.computercraft;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryComputerPortBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblock;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public final class BatteryComputerPortPeripheral implements IPeripheral {
    private static final Object[] NO_RESULTS = new Object[0];

    private final BatteryComputerPortBlockEntity computerPort;

    public BatteryComputerPortPeripheral(BatteryComputerPortBlockEntity computerPort) {
        this.computerPort = computerPort;
    }

    @Override
    public String getType() {
        return "big_battery";
    }

    @Override
    public Object getTarget() {
        return computerPort;
    }

    @LuaFunction(mainThread = true)
    public final Object[] getEnergyBalanceLastTick() {
        BatteryMultiblock multiblock = assembledMultiblock();
        return multiblock == null ? error("Big Battery multiblock is missing or unassembled.") : result(multiblock.controller().getLastTickBalance());
    }

    @LuaFunction(mainThread = true)
    public final Object[] getEnergyStored() {
        BatteryMultiblock multiblock = assembledMultiblock();
        return multiblock == null ? error("Big Battery multiblock is missing or unassembled.") : result(multiblock.controller().getStoredEnergy());
    }

    @LuaFunction(mainThread = true)
    public final Object[] getMaxEnergyStored() {
        BatteryMultiblock multiblock = assembledMultiblock();
        return multiblock == null ? error("Big Battery multiblock is missing or unassembled.") : result(multiblock.controller().getCapacity());
    }

    @LuaFunction(mainThread = true)
    public final Object[] getMaxElectrodeTransfer() {
        BatteryMultiblock multiblock = assembledMultiblock();
        if (multiblock == null) {
            return error("Big Battery multiblock is missing or unassembled.");
        }

        int maxTransfer = 0;
        for (BatteryPowerTapBlockEntity powerTap : multiblock.powerTaps()) {
            maxTransfer = Math.max(maxTransfer, powerTap.getTransferMax());
        }
        return result(maxTransfer);
    }

    @LuaFunction(mainThread = true)
    public final Object[] setAllElectrodeTransfer(IArguments arguments) throws LuaException {
        BatteryMultiblock multiblock = assembledMultiblock();
        if (multiblock == null) {
            return error("Big Battery multiblock is missing or unassembled.");
        }

        Integer transfer = readTransfer(arguments, 0);
        if (transfer == null) {
            return error("Transfer must be between 0 and " + Integer.MAX_VALUE + ".");
        }

        for (BatteryPowerTapBlockEntity powerTap : multiblock.powerTaps()) {
            powerTap.setTransfer(transfer);
        }
        return NO_RESULTS;
    }

    @LuaFunction(mainThread = true)
    public final Object[] setElectrodeTransfer(IArguments arguments) throws LuaException {
        BatteryMultiblock multiblock = assembledMultiblock();
        if (multiblock == null) {
            return error("Big Battery multiblock is missing or unassembled.");
        }

        BatteryPowerTapBlockEntity powerTap = findPowerTap(multiblock, arguments);
        if (powerTap == null) {
            return error("Power tap not found by zero-based index or label.");
        }

        Integer transfer = readTransfer(arguments, 1);
        if (transfer == null) {
            return error("Transfer must be between 0 and " + Integer.MAX_VALUE + ".");
        }

        powerTap.setTransfer(transfer);
        return NO_RESULTS;
    }

    @LuaFunction(mainThread = true)
    public final Object[] setIn(IArguments arguments) throws LuaException {
        BatteryMultiblock multiblock = assembledMultiblock();
        if (multiblock == null) {
            return error("Big Battery multiblock is missing or unassembled.");
        }

        BatteryPowerTapBlockEntity powerTap = findPowerTap(multiblock, arguments);
        if (powerTap == null) {
            return error("Power tap not found by zero-based index or label.");
        }

        powerTap.setInputMode();
        return NO_RESULTS;
    }

    @LuaFunction(mainThread = true)
    public final Object[] setOut(IArguments arguments) throws LuaException {
        BatteryMultiblock multiblock = assembledMultiblock();
        if (multiblock == null) {
            return error("Big Battery multiblock is missing or unassembled.");
        }

        BatteryPowerTapBlockEntity powerTap = findPowerTap(multiblock, arguments);
        if (powerTap == null) {
            return error("Power tap not found by zero-based index or label.");
        }

        powerTap.setOutputMode();
        return NO_RESULTS;
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof BatteryComputerPortPeripheral peripheral && peripheral.computerPort == computerPort;
    }

    @Nullable
    private BatteryPowerTapBlockEntity findPowerTap(BatteryMultiblock multiblock, IArguments arguments) throws LuaException {
        if (arguments.count() < 1) {
            return null;
        }

        Object selector = arguments.get(0);
        List<BatteryPowerTapBlockEntity> powerTaps = multiblock.powerTaps();
        if (selector instanceof String label) {
            for (BatteryPowerTapBlockEntity powerTap : powerTaps) {
                if (powerTap.getLabel().equals(label)) {
                    return powerTap;
                }
            }
            return null;
        }
        if (selector instanceof Number number) {
            int index = number.intValue();
            return index >= 0 && index < powerTaps.size() ? powerTaps.get(index) : null;
        }
        return null;
    }

    @Nullable
    private BatteryMultiblock assembledMultiblock() {
        BatteryMultiblock multiblock = computerPort.getMultiblock();
        return multiblock == null || !multiblock.isAssembled() ? null : multiblock;
    }

    @Nullable
    private static Integer readTransfer(IArguments arguments, int index) throws LuaException {
        if (arguments.count() <= index) {
            return null;
        }

        long transfer = arguments.getLong(index);
        return transfer < 0L || transfer > Integer.MAX_VALUE ? null : (int) transfer;
    }

    private static Object[] result(long value) {
        return new Object[]{value};
    }

    private static Object[] error(String message) {
        return new Object[]{null, message};
    }
}
