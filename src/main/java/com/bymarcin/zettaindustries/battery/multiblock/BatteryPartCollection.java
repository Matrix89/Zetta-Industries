package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;

public final class BatteryPartCollection {
    private final Map<BlockPos, BatteryPartBlockEntity> partsByPosition;

    public BatteryPartCollection(Map<BlockPos, BatteryPartBlockEntity> partsByPosition) {
        this.partsByPosition = Collections.unmodifiableMap(new LinkedHashMap<>(partsByPosition));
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
}
