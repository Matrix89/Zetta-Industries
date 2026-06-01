package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryElectrodeBlockEntity extends BlockEntity {
    public BatteryElectrodeBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_ELECTRODE.get(), pos, state);
    }
}
