package com.bymarcin.zettaindustries.battery.blockentity;

import com.bymarcin.zettaindustries.battery.multiblock.BatteryMultiblockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class BatteryPartBlockEntity extends BlockEntity {
    private static final String TAG_ASSEMBLED = "ZettaBatteryAssembled";
    private static final String TAG_VALIDATION_ERROR = "ZettaBatteryValidationError";

    private final BatteryPartRole role;
    private boolean assembled;
    @Nullable
    private String lastValidationError;

    protected BatteryPartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, BatteryPartRole role) {
        super(type, pos, state);
        this.role = role;
    }

    public BatteryPartRole getRole() {
        return role;
    }

    public boolean isAssembled() {
        return assembled;
    }

    public void setAssembled(boolean assembled) {
        if (this.assembled == assembled) {
            return;
        }

        this.assembled = assembled;
        setChanged();
    }

    @Nullable
    public String getLastValidationError() {
        return lastValidationError;
    }

    public void setLastValidationError(String lastValidationError) {
        if (lastValidationError.equals(this.lastValidationError)) {
            return;
        }

        this.lastValidationError = lastValidationError;
        setChanged();
    }

    public void clearLastValidationError() {
        if (this.lastValidationError == null) {
            return;
        }

        this.lastValidationError = null;
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide()) {
            BatteryMultiblockRegistry.markDirtyAround(level, worldPosition);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.assembled = tag.getBoolean(TAG_ASSEMBLED);
        this.lastValidationError = tag.contains(TAG_VALIDATION_ERROR) ? tag.getString(TAG_VALIDATION_ERROR) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(TAG_ASSEMBLED, assembled);
        if (lastValidationError != null) {
            tag.putString(TAG_VALIDATION_ERROR, lastValidationError);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
