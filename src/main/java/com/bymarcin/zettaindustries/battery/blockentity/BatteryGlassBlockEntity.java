package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BatteryGlassBlockEntity extends BlockEntity {
    public BatteryGlassBlockEntity(BlockPos pos, BlockState state) {
        super(BatteryBlockEntities.BATTERY_GLASS.get(), pos, state);
    }
}
