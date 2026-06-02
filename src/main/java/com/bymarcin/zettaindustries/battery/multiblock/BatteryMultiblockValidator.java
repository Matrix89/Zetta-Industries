package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.BatteryFluids;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryElectrodeBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartPosition;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartRole;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;

public final class BatteryMultiblockValidator {
    private static final int MIN_PARTS = 3 * 3 * 4;
    private static final int MAX_SIZE = 32;

    private BatteryMultiblockValidator() {
    }

    public static BatteryPartCollection discover(Level level, BlockPos start) {
        Map<BlockPos, BatteryPartBlockEntity> parts = new LinkedHashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());

        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            if (parts.containsKey(pos) || !level.isLoaded(pos)) {
                continue;
            }

            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof BatteryPartBlockEntity part)) {
                continue;
            }

            parts.put(pos, part);
            for (Direction direction : Direction.values()) {
                queue.add(pos.relative(direction).immutable());
            }
        }

        return new BatteryPartCollection(parts);
    }

    public static BatteryMultiblock validate(Level level, BatteryPartCollection parts) throws BatteryValidationException {
        if (parts.size() < MIN_PARTS) {
            throw new BatteryValidationException("Machine is too small.");
        }

        BatteryBounds bounds = BatteryBounds.from(parts);
        if (bounds.sizeX() > MAX_SIZE) {
            throw new BatteryValidationException("Machine is too large, it may be at most 32 blocks in the X dimension");
        }
        if (bounds.sizeY() > MAX_SIZE) {
            throw new BatteryValidationException("Machine is too large, it may be at most 32 blocks in the Y dimension");
        }
        if (bounds.sizeZ() > MAX_SIZE) {
            throw new BatteryValidationException("Machine is too large, it may be at most 32 blocks in the Z dimension");
        }

        int controllers = 0;
        int powerTaps = 0;
        int electrolytes = 0;

        for (BlockPos mutablePos : BlockPos.betweenClosed(bounds.min(), bounds.max())) {
            BlockPos pos = mutablePos.immutable();
            BatteryPartPosition position = bounds.classify(pos);
            BatteryPartBlockEntity part = partAt(level, pos);

            if (part != null) {
                validatePartPosition(part, position, pos);
                if (part.getRole() == BatteryPartRole.CONTROLLER) controllers++;
                if (part.getRole() == BatteryPartRole.POWER_TAP) powerTaps++;
                continue;
            }

            if (position == BatteryPartPosition.INTERIOR) {
                validateInterior(level, pos);
                if (isElectrolyteSource(level, pos)) electrolytes++;
            } else {
                throw new BatteryValidationException(format(pos, "Missing battery part in the battery exterior"));
            }
        }

        if (controllers == 0) {
            throw new BatteryValidationException("BigBattery must have controler");
        }
        if (controllers > 1) {
            throw new BatteryValidationException("BigBattery have too many controlers");
        }
        if (powerTaps == 0) {
            throw new BatteryValidationException("BigBattery must have power tap");
        }
        if (electrolytes == 0) {
            throw new BatteryValidationException("BigBattery must have electrolyte");
        }

        validateElectrodeColumns(level, bounds);
        return new BatteryMultiblock(parts, bounds);
    }

    private static BatteryPartBlockEntity partAt(Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof BatteryPartBlockEntity part ? part : null;
    }

    private static void validatePartPosition(BatteryPartBlockEntity part, BatteryPartPosition position, BlockPos pos) throws BatteryValidationException {
        if (part.getRole().isValidFor(position)) {
            return;
        }

        throw new BatteryValidationException(format(pos, switch (part.getRole()) {
            case WALL -> "Wall may not be placed in the battery's interior";
            case POWER_TAP -> "Power tap must be placed in the battery top";
            case GLASS -> "Glass may only be placed in the battery top or sides";
            case ELECTRODE -> "Electrode may only be placed in the battery interior";
            case CONTROLLER -> "Controller may only be placed in the battery sides";
            case COMPUTER_PORT -> "Computer port may only be placed in the battery sides";
        }));
    }

    private static void validateInterior(Level level, BlockPos pos) throws BatteryValidationException {
        if (level.getBlockState(pos).isAir()) {
            return;
        }

        FluidState fluidState = level.getFluidState(pos);
        if (!fluidState.isEmpty()) {
            return;
        }

        throw new BatteryValidationException(format(pos, "Unrecognized block, not valid for the battery's interior"));
    }

    private static boolean isElectrolyteSource(Level level, BlockPos pos) {
        FluidState fluidState = level.getFluidState(pos);
        return fluidState.isSourceOfType(BatteryFluids.SULFUROUS_ACID.get());
    }

    private static void validateElectrodeColumns(Level level, BatteryBounds bounds) throws BatteryValidationException {
        for (BlockPos mutablePos : BlockPos.betweenClosed(bounds.min(), bounds.max())) {
            BlockPos pos = mutablePos.immutable();
            if (!(partAt(level, pos) instanceof BatteryElectrodeBlockEntity)) {
                continue;
            }

            BatteryPartBlockEntity above = partAt(level, pos.above());
            if (!(above instanceof BatteryElectrodeBlockEntity) && !(above instanceof BatteryPowerTapBlockEntity)) {
                throw new BatteryValidationException(format(pos, "Electrode must be part of a vertical column that reaches a power tap"));
            }
        }
    }

    private static String format(BlockPos pos, String message) {
        return String.format("%d, %d, %d - %s", pos.getX(), pos.getY(), pos.getZ(), message);
    }
}
