package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.menu.BatteryControllerMenu;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BatteryMenus {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, ZettaIndustries.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<BatteryControllerMenu>> BATTERY_CONTROLLER = MENU_TYPES.register(
            "batterycontroller",
            () -> IMenuTypeExtension.create(BatteryControllerMenu::new)
    );

    public static final DeferredHolder<MenuType<?>, MenuType<BatteryPowerTapMenu>> BATTERY_POWER_TAP = MENU_TYPES.register(
            "batterypowertap",
            () -> IMenuTypeExtension.create(BatteryPowerTapMenu::new)
    );

    private BatteryMenus() {
    }
}
