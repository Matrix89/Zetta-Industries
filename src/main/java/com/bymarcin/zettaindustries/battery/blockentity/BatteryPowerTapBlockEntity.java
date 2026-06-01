package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryPowerTapBlockEntity extends BlockEntity {
    public BatteryPowerTapBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_POWER_TAP.get(), pos, state);
    }
}
