package com.bymarcin.zettaindustries;

import com.bymarcin.zettaindustries.battery.BatteryModule;
import com.bymarcin.zettaindustries.registry.ZettaBlocks;
import com.bymarcin.zettaindustries.registry.ZettaCreativeTabs;
import com.bymarcin.zettaindustries.registry.ZettaItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ZettaIndustries.MOD_ID)
public final class ZettaIndustries {
    public static final String MOD_ID = "zettaindustries";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ZettaIndustries(IEventBus modBus, ModContainer modContainer) {
        ZettaBlocks.BLOCKS.register(modBus);
        ZettaItems.ITEMS.register(modBus);
        BatteryModule.register(modBus, modContainer);
        ZettaCreativeTabs.CREATIVE_MODE_TABS.register(modBus);

        LOGGER.info("Loaded Zetta Industries NeoForge port shell");
    }
}
