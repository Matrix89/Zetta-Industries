package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

public class BatteryPowerTapBlock extends BatteryPartBlock {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final IntegerProperty IO = IntegerProperty.create("io", INPUT, OUTPUT);

    public BatteryPowerTapBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(IO, INPUT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(IO);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryPowerTapBlockEntity(pos, state);
    }
}
