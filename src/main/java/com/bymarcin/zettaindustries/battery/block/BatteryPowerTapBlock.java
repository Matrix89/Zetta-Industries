package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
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

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof BatteryPowerTapBlockEntity powerTap)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                int nextMode = state.getValue(IO) == INPUT ? OUTPUT : INPUT;
                level.setBlock(pos, state.setValue(IO, nextMode), Block.UPDATE_CLIENTS);
                powerTap.invalidateCapabilities();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        openMenu(level, pos, player, powerTap);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof BatteryPowerTapBlockEntity powerTap)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        openMenu(level, pos, player, powerTap);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void openMenu(Level level, BlockPos pos, Player player, BatteryPowerTapBlockEntity powerTap) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(
                    new SimpleMenuProvider(
                            (containerId, inventory, menuPlayer) -> new BatteryPowerTapMenu(containerId, inventory, powerTap),
                            Component.translatable("container.zettaindustries.batterypowertap")
                    ),
                    buffer -> {
                        buffer.writeBlockPos(pos);
                        buffer.writeUtf(powerTap.getLabel(), 64);
                    }
            );
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != BatteryBlockEntities.BATTERY_POWER_TAP.get()) {
            return null;
        }
        return (tickerLevel, pos, tickerState, blockEntity) -> BatteryPowerTapBlockEntity.serverTick(
                tickerLevel,
                pos,
                tickerState,
                (BatteryPowerTapBlockEntity) blockEntity
        );
    }
}
