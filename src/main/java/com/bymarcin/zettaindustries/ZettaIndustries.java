package com.bymarcin.zettaindustries;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ZettaIndustries.MOD_ID)
public final class ZettaIndustries {
    public static final String MOD_ID = "zettaindustries";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ZettaIndustries(IEventBus modBus) {
        LOGGER.info("Loaded empty Zetta Industries NeoForge port shell");
    }
}
