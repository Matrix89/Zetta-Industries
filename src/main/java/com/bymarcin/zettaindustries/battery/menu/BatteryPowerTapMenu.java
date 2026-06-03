package com.bymarcin.zettaindustries.battery.menu;

import com.bymarcin.zettaindustries.battery.BatteryMenus;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BatteryPowerTapMenu extends AbstractContainerMenu {
    private final BatteryPowerTapBlockEntity powerTap;
    private final BlockPos pos;
    private final SyncedIntSlot transferCurrent;
    private final SyncedIntSlot transferMax;
    private String label;

    public BatteryPowerTapMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, findPowerTap(inventory, data.readBlockPos()), data.readUtf(64));
    }

    public BatteryPowerTapMenu(int containerId, Inventory inventory, BatteryPowerTapBlockEntity powerTap) {
        this(containerId, inventory, powerTap, powerTap.getLabel());
    }

    private BatteryPowerTapMenu(int containerId, Inventory inventory, BatteryPowerTapBlockEntity powerTap, String label) {
        super(BatteryMenus.BATTERY_POWER_TAP.get(), containerId);
        this.powerTap = powerTap;
        this.pos = powerTap.getBlockPos();
        this.label = label;
        this.transferCurrent = new SyncedIntSlot(powerTap::getTransferCurrent);
        this.transferMax = new SyncedIntSlot(powerTap::getTransferMax);
        addDataSlot(transferCurrent);
        addDataSlot(transferMax);
    }

    public BlockPos getPowerTapPos() {
        return pos;
    }

    public int getTransferCurrent() {
        return transferCurrent.get();
    }

    public void setTransferCurrent(int transferCurrent) {
        this.transferCurrent.set(transferCurrent);
    }

    public void setTransferValues(int transferCurrent, int transferMax) {
        this.transferCurrent.set(transferCurrent);
        this.transferMax.set(transferMax);
    }

    public int getTransferMax() {
        return transferMax.get();
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) == powerTap && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    private static BatteryPowerTapBlockEntity findPowerTap(Inventory inventory, BlockPos pos) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof BatteryPowerTapBlockEntity powerTap) {
            return powerTap;
        }
        throw new IllegalStateException("Missing Big Battery power tap at " + pos);
    }

    private static final class SyncedIntSlot extends DataSlot {
        private final IntSupplier supplier;
        private int value;
        private boolean hasSyncedValue;

        private SyncedIntSlot(IntSupplier supplier) {
            this.supplier = supplier;
        }

        @Override
        public int get() {
            if (!hasSyncedValue) {
                return supplier.getAsInt();
            }
            return value;
        }

        @Override
        public void set(int value) {
            this.value = value;
            this.hasSyncedValue = true;
        }
    }

    private interface IntSupplier {
        int getAsInt();
    }
}
