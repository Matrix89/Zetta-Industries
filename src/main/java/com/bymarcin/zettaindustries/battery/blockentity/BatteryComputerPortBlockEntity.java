package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblock;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BatteryComputerPortBlockEntity extends BatteryPartBlockEntity {
    public BatteryComputerPortBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_COMPUTER_PORT.get(), pos, state, BatteryPartRole.COMPUTER_PORT);
    }

    @Nullable
    public BatteryMultiblock getMultiblock() {
        return level == null ? null : BatteryMultiblockRegistry.get(level, getBlockPos());
    }
}
