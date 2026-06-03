package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryWallBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BatteryWallBlock extends BatteryPartBlock {
    public static final EnumProperty<CasingShape> SIDE = EnumProperty.create("side", CasingShape.class);

    public BatteryWallBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SIDE, CasingShape.CASING_METADATA_BASE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(SIDE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryWallBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (!(level.getBlockEntity(pos) instanceof BatteryWallBlockEntity wall)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            String validationError = wall.getLastValidationError();
            if (validationError != null && !validationError.isBlank()) {
                player.sendSystemMessage(Component.literal(validationError));
            } else if (wall.isAssembled()) {
                player.sendSystemMessage(Component.literal("Block is connected to a battery."));
            } else {
                player.sendSystemMessage(Component.literal("Block is not connected to a battery..."));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public enum CasingShape implements StringRepresentable {
        CASING_METADATA_BASE("casing_metadata_base"),
        CASING_CORNER("casing_corner"),
        CASING_EASTWEST("casing_eastwest"),
        CASING_NORTHSOUTH("casing_northsouth"),
        CASING_VERTICAL("casing_vertical"),
        CASING_CENTER("casing_center");

        private final String serializedName;

        CasingShape(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
