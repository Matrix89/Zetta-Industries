package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryComputerPortBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryElectrodeBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryGlassBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryWallBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BatteryBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(
            Registries.BLOCK_ENTITY_TYPE,
            ZettaIndustries.MOD_ID
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryWallBlockEntity>> BATTERY_WALL = BLOCK_ENTITY_TYPES.register(
            "batterywall",
            () -> BlockEntityType.Builder.of(BatteryWallBlockEntity::new, BatteryBlocks.BATTERY_WALL.get()).build(null)
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryPowerTapBlockEntity>> BATTERY_POWER_TAP = BLOCK_ENTITY_TYPES.register(
            "batterypowertap",
            () -> BlockEntityType.Builder.of(BatteryPowerTapBlockEntity::new, BatteryBlocks.BATTERY_POWER_TAP.get()).build(null)
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryGlassBlockEntity>> BATTERY_GLASS = BLOCK_ENTITY_TYPES.register(
            "batteryglass",
            () -> BlockEntityType.Builder.of(BatteryGlassBlockEntity::new, BatteryBlocks.BATTERY_GLASS.get()).build(null)
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryElectrodeBlockEntity>> BATTERY_ELECTRODE = BLOCK_ENTITY_TYPES.register(
            "batteryelectrode",
            () -> BlockEntityType.Builder.of(BatteryElectrodeBlockEntity::new, BatteryBlocks.BATTERY_ELECTRODE.get()).build(null)
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryControllerBlockEntity>> BATTERY_CONTROLLER = BLOCK_ENTITY_TYPES.register(
            "batterycontroller",
            () -> BlockEntityType.Builder.of(BatteryControllerBlockEntity::new, BatteryBlocks.BATTERY_CONTROLLER.get()).build(null)
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryComputerPortBlockEntity>> BATTERY_COMPUTER_PORT = BLOCK_ENTITY_TYPES.register(
            "batterycomputerport",
            () -> BlockEntityType.Builder.of(BatteryComputerPortBlockEntity::new, BatteryBlocks.BATTERY_COMPUTER_PORT.get()).build(null)
    );

    private BatteryBlockEntities() {
    }
}
