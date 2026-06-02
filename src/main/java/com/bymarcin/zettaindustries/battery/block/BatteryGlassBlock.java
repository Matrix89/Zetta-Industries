package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryGlassBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

public class BatteryGlassBlock extends BatteryPartBlock {
    public static final IntegerProperty CONNECTIONS = IntegerProperty.create("connections", 0, 15);

    public BatteryGlassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CONNECTIONS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(CONNECTIONS);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryGlassBlockEntity(pos, state);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction direction) {
        return adjacentBlockState.getBlock() instanceof BatteryGlassBlock || super.skipRendering(state, adjacentBlockState, direction);
    }
}
