package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public final class BatteryElectrolytes {
    private static final Map<Fluid, Long> VALUES_BY_FLUID = new HashMap<>();

    private BatteryElectrolytes() {
    }

    public static void reloadFromConfig() {
        Map<Fluid, Long> parsed = new HashMap<>();
        List<? extends String> entries = BatteryConfig.ELECTROLYTE_FLUID_LIST.get();

        for (String entry : entries) {
            parseEntry(entry, parsed);
        }

        VALUES_BY_FLUID.clear();
        VALUES_BY_FLUID.putAll(parsed);
    }

    public static boolean isSourceFluid(Level level, BlockPos pos) {
        FluidState fluidState = level.getFluidState(pos);
        return !fluidState.isEmpty() && fluidState.isSource();
    }

    public static long getElectrolyteValue(Level level, BlockPos pos) {
        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.isEmpty() || !fluidState.isSource()) {
            return 0L;
        }

        return VALUES_BY_FLUID.getOrDefault(fluidState.getType(), 0L);
    }

    private static void parseEntry(String entry, Map<Fluid, Long> electrolytes) {
        int separator = entry.lastIndexOf(':');
        if (separator <= 0 || separator == entry.length() - 1) {
            ZettaIndustries.LOGGER.warn("Ignoring invalid Big Battery electrolyte config entry '{}'; expected fluidname:energyPerBlock", entry);
            return;
        }

        String fluidName = entry.substring(0, separator);
        String valueText = entry.substring(separator + 1);
        ResourceLocation fluidId = parseFluidId(fluidName);
        if (fluidId == null) {
            ZettaIndustries.LOGGER.warn("Ignoring invalid Big Battery electrolyte fluid id '{}' in entry '{}'", fluidName, entry);
            return;
        }

        Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
        if (fluid == null || !BuiltInRegistries.FLUID.containsKey(fluidId)) {
            ZettaIndustries.LOGGER.warn("Ignoring unknown Big Battery electrolyte fluid '{}' in entry '{}'", fluidId, entry);
            return;
        }

        long value;
        try {
            value = Long.parseLong(valueText);
        } catch (NumberFormatException exception) {
            ZettaIndustries.LOGGER.warn("Ignoring invalid Big Battery electrolyte capacity '{}' in entry '{}'", valueText, entry);
            return;
        }

        if (value <= 0L) {
            ZettaIndustries.LOGGER.warn("Ignoring non-positive Big Battery electrolyte capacity '{}' in entry '{}'", value, entry);
            return;
        }

        long multiplied = Math.round(value * BatteryConfig.ENERGY_MULTIPLIER.get());
        if (multiplied <= 0L) {
            ZettaIndustries.LOGGER.warn("Ignoring Big Battery electrolyte entry '{}' because its multiplied capacity is not positive", entry);
            return;
        }

        electrolytes.put(fluid, multiplied);
    }

    private static ResourceLocation parseFluidId(String fluidName) {
        if (fluidName.indexOf(':') >= 0) {
            return ResourceLocation.tryParse(fluidName);
        }
        return ResourceLocation.tryBuild(ZettaIndustries.MOD_ID, fluidName);
    }
}
