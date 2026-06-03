package com.bymarcin.zettaindustries.battery.compat.computercraft;

import com.bymarcin.zettaindustries.battery.BatteryBlockEntities;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class BatteryComputerCraftIntegration {
    private BatteryComputerCraftIntegration() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                PeripheralCapability.get(),
                BatteryBlockEntities.BATTERY_COMPUTER_PORT.get(),
                (computerPort, side) -> new BatteryComputerPortPeripheral(computerPort)
        );
    }
}
