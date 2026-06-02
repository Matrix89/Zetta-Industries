package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartPosition;
import net.minecraft.core.BlockPos;

public record BatteryBounds(BlockPos min, BlockPos max) {
    public static BatteryBounds from(BatteryPartCollection parts) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (BlockPos pos : parts.positions()) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }

        return new BatteryBounds(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
    }

    public int sizeX() {
        return max.getX() - min.getX() + 1;
    }

    public int sizeY() {
        return max.getY() - min.getY() + 1;
    }

    public int sizeZ() {
        return max.getZ() - min.getZ() + 1;
    }

    public BatteryPartPosition classify(BlockPos pos) {
        int extremes = 0;
        if (pos.getX() == min.getX()) extremes++;
        if (pos.getX() == max.getX()) extremes++;
        if (pos.getY() == min.getY()) extremes++;
        if (pos.getY() == max.getY()) extremes++;
        if (pos.getZ() == min.getZ()) extremes++;
        if (pos.getZ() == max.getZ()) extremes++;

        if (extremes >= 2) {
            return BatteryPartPosition.FRAME;
        }
        if (extremes == 1 && pos.getY() == max.getY()) {
            return BatteryPartPosition.TOP;
        }
        if (extremes == 1 && pos.getY() == min.getY()) {
            return BatteryPartPosition.BOTTOM;
        }
        if (extremes == 1) {
            return BatteryPartPosition.SIDE;
        }
        return BatteryPartPosition.INTERIOR;
    }
}
