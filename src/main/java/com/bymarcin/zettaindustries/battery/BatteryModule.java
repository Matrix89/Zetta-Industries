package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.compat.computercraft.BatteryComputerCraftIntegration;
import com.bymarcin.zettaindustries.battery.network.BatteryPayloads;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BatteryModule {
    private BatteryModule() {
    }

    public static void register(IEventBus modBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, BatteryConfig.SPEC);
        BatteryBlocks.BLOCKS.register(modBus);
        BatteryItems.ITEMS.register(modBus);
        BatteryBlockEntities.BLOCK_ENTITY_TYPES.register(modBus);
        BatteryMenus.MENU_TYPES.register(modBus);
        BatteryFluids.FLUID_TYPES.register(modBus);
        BatteryFluids.FLUIDS.register(modBus);
        modBus.addListener(BatteryModule::onConfigLoaded);
        modBus.addListener(BatteryModule::onConfigReloaded);
        modBus.addListener(BatteryModule::registerCapabilities);
        modBus.addListener(BatteryModule::registerPayloads);
    }

    private static void onConfigLoaded(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == BatteryConfig.SPEC) {
            BatteryElectrolytes.reloadFromConfig();
        }
    }

    private static void onConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == BatteryConfig.SPEC) {
            BatteryElectrolytes.reloadFromConfig();
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                BatteryBlockEntities.BATTERY_POWER_TAP.get(),
                (powerTap, side) -> powerTap.getEnergyStorage(side)
        );
        if (ModList.get().isLoaded("computercraft")) {
            BatteryComputerCraftIntegration.registerCapabilities(event);
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        BatteryPayloads.register(event);
    }
}
