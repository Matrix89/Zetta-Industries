package com.bymarcin.zettaindustries.battery.menu;

import com.bymarcin.zettaindustries.battery.BatteryMenus;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BatteryControllerMenu extends AbstractContainerMenu {
    private final BatteryControllerBlockEntity controller;
    private final BlockPos pos;
    private final SyncedLongPartSlot storedLow;
    private final SyncedLongPartSlot storedHigh;
    private final SyncedLongPartSlot capacityLow;
    private final SyncedLongPartSlot capacityHigh;

    public BatteryControllerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, findController(inventory, data.readBlockPos()));
    }

    public BatteryControllerMenu(int containerId, Inventory inventory, BatteryControllerBlockEntity controller) {
        super(BatteryMenus.BATTERY_CONTROLLER.get(), containerId);
        this.controller = controller;
        this.pos = controller.getBlockPos();
        this.storedLow = new SyncedLongPartSlot(controller::getStoredEnergy, false);
        this.storedHigh = new SyncedLongPartSlot(controller::getStoredEnergy, true);
        this.capacityLow = new SyncedLongPartSlot(controller::getCapacity, false);
        this.capacityHigh = new SyncedLongPartSlot(controller::getCapacity, true);
        addDataSlot(storedLow);
        addDataSlot(storedHigh);
        addDataSlot(capacityLow);
        addDataSlot(capacityHigh);
    }

    public long getStoredEnergy() {
        return combine(storedLow.get(), storedHigh.get());
    }

    public BlockPos getControllerPos() {
        return pos;
    }

    public void setEnergyValues(long storedEnergy, long capacity) {
        storedLow.set((int) storedEnergy);
        storedHigh.set((int) (storedEnergy >>> 32));
        capacityLow.set((int) capacity);
        capacityHigh.set((int) (capacity >>> 32));
    }

    public long getCapacity() {
        return combine(capacityLow.get(), capacityHigh.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) == controller && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    private static BatteryControllerBlockEntity findController(Inventory inventory, BlockPos pos) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof BatteryControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Missing Big Battery controller at " + pos);
    }

    private static final class SyncedLongPartSlot extends DataSlot {
        private final LongSupplier supplier;
        private final boolean high;
        private int value;
        private boolean hasSyncedValue;

        private SyncedLongPartSlot(LongSupplier supplier, boolean high) {
            this.supplier = supplier;
            this.high = high;
        }

        @Override
        public int get() {
            if (!hasSyncedValue) {
                long supplied = supplier.getAsLong();
                return high ? (int) (supplied >>> 32) : (int) supplied;
            }
            return value;
        }

        @Override
        public void set(int value) {
            this.value = value;
            this.hasSyncedValue = true;
        }
    }

    private static long combine(int low, int high) {
        return Integer.toUnsignedLong(low) | ((long) high << 32);
    }

    private interface LongSupplier {
        long getAsLong();
    }
}
