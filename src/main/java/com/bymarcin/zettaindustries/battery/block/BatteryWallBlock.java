package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryWallBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BatteryWallBlock extends BatteryPartBlock {
    public BatteryWallBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryWallBlockEntity(pos, state);
    }
}
