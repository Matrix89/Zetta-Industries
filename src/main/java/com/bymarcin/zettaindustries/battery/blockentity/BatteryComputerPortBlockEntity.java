package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryComputerPortBlockEntity extends BatteryPartBlockEntity {
    public BatteryComputerPortBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_COMPUTER_PORT.get(), pos, state, BatteryPartRole.COMPUTER_PORT);
    }
}
