package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

public class BatteryControllerBlock extends BatteryPartBlock {
    public static final BooleanProperty ON_OFF = BooleanProperty.create("on_off");

    public BatteryControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ON_OFF, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(ON_OFF);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryControllerBlockEntity(pos, state);
    }
}
