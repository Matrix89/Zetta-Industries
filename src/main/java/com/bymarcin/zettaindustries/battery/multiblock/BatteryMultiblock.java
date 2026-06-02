package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import java.util.Comparator;
import net.minecraft.core.BlockPos;

public final class BatteryMultiblock {
    private final BatteryPartCollection parts;
    private final BatteryBounds bounds;
    private final BlockPos referencePosition;
    private boolean assembled;

    public BatteryMultiblock(BatteryPartCollection parts, BatteryBounds bounds) {
        this.parts = parts;
        this.bounds = bounds;
        this.referencePosition = parts.positions().stream()
                .min(Comparator.comparingInt((BlockPos pos) -> pos.getX())
                        .thenComparingInt(pos -> pos.getY())
                        .thenComparingInt(pos -> pos.getZ()))
                .orElseThrow();
    }

    public BatteryPartCollection parts() {
        return parts;
    }

    public BatteryBounds bounds() {
        return bounds;
    }

    public BlockPos referencePosition() {
        return referencePosition;
    }

    public boolean contains(BlockPos pos) {
        return parts.contains(pos);
    }

    public boolean isAssembled() {
        return assembled;
    }

    public void assemble() {
        assembled = true;
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            part.clearLastValidationError();
            part.setAssembled(true);
        }
    }

    public void disassemble() {
        assembled = false;
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            part.setAssembled(false);
        }
    }
}
