package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryComputerPortBlockEntity;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblock;
import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BatteryComputerPortBlock extends BatteryPartBlock {
    public BatteryComputerPortBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryComputerPortBlockEntity(pos, state);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (!direction.getAxis().isHorizontal()) {
            return 0;
        }

        BatteryMultiblock multiblock = level instanceof net.minecraft.world.level.Level realLevel
                ? BatteryMultiblockRegistry.get(realLevel, pos)
                : null;
        if (multiblock == null || !multiblock.isAssembled()) {
            return 0;
        }
        return multiblock.controller().getRedstoneSignal();
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        return direction != null && direction.getAxis().isHorizontal();
    }
}
