package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryWallBlockEntity extends BatteryPartBlockEntity {
    public BatteryWallBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_WALL.get(), pos, state, BatteryPartRole.WALL);
    }
}
