package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryComputerPortBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryElectrodeBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;

public final class BatteryPartCollection {
    private final Map<BlockPos, BatteryPartBlockEntity> partsByPosition;
    private final BatteryControllerBlockEntity controller;
    private final List<BatteryPowerTapBlockEntity> powerTaps;
    private final List<BatteryComputerPortBlockEntity> computerPorts;
    private final List<BatteryElectrodeBlockEntity> electrodes;
    private final Set<BlockPos> electrodePositions;

    public BatteryPartCollection(Map<BlockPos, BatteryPartBlockEntity> partsByPosition) {
        this.partsByPosition = Collections.unmodifiableMap(new LinkedHashMap<>(partsByPosition));

        BatteryControllerBlockEntity foundController = null;
        List<BatteryPowerTapBlockEntity> foundPowerTaps = new ArrayList<>();
        List<BatteryComputerPortBlockEntity> foundComputerPorts = new ArrayList<>();
        List<BatteryElectrodeBlockEntity> foundElectrodes = new ArrayList<>();
        List<BlockPos> foundElectrodePositions = new ArrayList<>();
        for (BatteryPartBlockEntity part : this.partsByPosition.values()) {
            if (part instanceof BatteryControllerBlockEntity controller) {
                foundController = controller;
            } else if (part instanceof BatteryPowerTapBlockEntity powerTap) {
                foundPowerTaps.add(powerTap);
            } else if (part instanceof BatteryComputerPortBlockEntity computerPort) {
                foundComputerPorts.add(computerPort);
            } else if (part instanceof BatteryElectrodeBlockEntity electrode) {
                foundElectrodes.add(electrode);
                foundElectrodePositions.add(electrode.getBlockPos());
            }
        }

        foundPowerTaps.sort(Comparator.comparingInt((BatteryPowerTapBlockEntity tap) -> tap.getBlockPos().getX())
                .thenComparingInt(tap -> tap.getBlockPos().getY())
                .thenComparingInt(tap -> tap.getBlockPos().getZ()));

        this.controller = foundController;
        this.powerTaps = List.copyOf(foundPowerTaps);
        this.computerPorts = List.copyOf(foundComputerPorts);
        this.electrodes = List.copyOf(foundElectrodes);
        this.electrodePositions = Set.copyOf(foundElectrodePositions);
    }

    public int size() {
        return partsByPosition.size();
    }

    public boolean contains(BlockPos pos) {
        return partsByPosition.containsKey(pos);
    }

    public BatteryPartBlockEntity get(BlockPos pos) {
        return partsByPosition.get(pos);
    }

    public Set<BlockPos> positions() {
        return partsByPosition.keySet();
    }

    public Collection<BatteryPartBlockEntity> blockEntities() {
        return partsByPosition.values();
    }

    public BatteryControllerBlockEntity controller() {
        if (controller == null) {
            throw new IllegalStateException("Assembled Big Battery has no controller");
        }
        return controller;
    }

    public List<BatteryPowerTapBlockEntity> powerTaps() {
        return powerTaps;
    }

    public List<BatteryComputerPortBlockEntity> computerPorts() {
        return computerPorts;
    }

    public List<BatteryElectrodeBlockEntity> electrodes() {
        return electrodes;
    }

    public boolean hasElectrode(BlockPos pos) {
        return electrodePositions.contains(pos);
    }
}
