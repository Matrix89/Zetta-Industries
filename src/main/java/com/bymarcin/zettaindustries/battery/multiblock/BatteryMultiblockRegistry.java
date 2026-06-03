package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public final class BatteryMultiblockRegistry {
    private static final Map<ResourceKey<Level>, Map<BlockPos, BatteryMultiblock>> MULTIBLOCKS_BY_DIMENSION = new HashMap<>();

    private BatteryMultiblockRegistry() {
    }

    public static BatteryMultiblock get(Level level, BlockPos pos) {
        return dimensionMap(level).get(pos);
    }

    public static void markDirtyAround(Level level, BlockPos pos) {
        markDirtyAround(level, pos, null);
    }

    public static void markDirtyAroundRemoval(Level level, BlockPos pos) {
        markDirtyAround(level, pos, pos);
    }

    private static void markDirtyAround(Level level, BlockPos pos, @Nullable BlockPos removedPos) {
        if (level.isClientSide()) {
            return;
        }

        Set<BlockPos> starts = new HashSet<>();
        starts.add(pos.immutable());
        for (Direction direction : Direction.values()) {
            starts.add(pos.relative(direction).immutable());
        }

        for (BlockPos start : starts) {
            disassembleAt(level, start, removedPos);
        }

        Set<BlockPos> processed = new HashSet<>();
        for (BlockPos start : starts) {
            BlockEntity blockEntity = level.getBlockEntity(start);
            if (!(blockEntity instanceof BatteryPartBlockEntity) || processed.contains(start)) {
                continue;
            }

            BatteryPartCollection parts = BatteryMultiblockValidator.discover(level, start);
            processed.addAll(parts.positions());
            validateAndStore(level, parts);
        }
    }

    private static void validateAndStore(Level level, BatteryPartCollection parts) {
        try {
            BatteryMultiblock multiblock = BatteryMultiblockValidator.validate(level, parts);
            multiblock.assemble(level);
            for (BlockPos partPos : parts.positions()) {
                dimensionMap(level).put(partPos, multiblock);
            }
            ZettaIndustries.LOGGER.debug("Assembled Big Battery at {} with {} parts", multiblock.referencePosition(), parts.size());
        } catch (BatteryValidationException exception) {
            for (BatteryPartBlockEntity part : parts.blockEntities()) {
                part.setAssembled(false);
                part.setLastValidationError(exception.getMessage());
            }
        }
    }

    private static void disassembleAt(Level level, BlockPos pos, @Nullable BlockPos removedPos) {
        BatteryMultiblock multiblock = dimensionMap(level).remove(pos);
        if (multiblock == null) {
            return;
        }

        multiblock.disassemble(level, removedPos);
        for (BlockPos partPos : multiblock.parts().positions()) {
            dimensionMap(level).remove(partPos);
        }
    }

    private static Map<BlockPos, BatteryMultiblock> dimensionMap(Level level) {
        return MULTIBLOCKS_BY_DIMENSION.computeIfAbsent(level.dimension(), ignored -> new HashMap<>());
    }
}
