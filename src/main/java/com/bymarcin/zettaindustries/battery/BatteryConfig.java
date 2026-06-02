package com.bymarcin.zettaindustries.battery;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class BatteryConfig {
    public static final int MAX_SIZE = 32;
    public static final long DEFAULT_SULFUROUS_ACID_CAPACITY = 150_000_000L;
    public static final int DEFAULT_ELECTRODE_TRANSFER_RATE = 2_500;
    public static final double DEFAULT_ENERGY_MULTIPLIER = 1.0D;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ENERGY_MULTIPLIER;
    public static final ModConfigSpec.IntValue ELECTRODE_TRANSFER_RATE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ELECTROLYTE_FLUID_LIST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("BigBattery");

        ENERGY_MULTIPLIER = builder
                .comment("Multiplier applied to configured Big Battery electrolyte capacity values.")
                .defineInRange("energyMultiplier", DEFAULT_ENERGY_MULTIPLIER, 0.0D, Double.MAX_VALUE);
        ELECTRODE_TRANSFER_RATE = builder
                .comment("Energy transferred per electrode each tick in later energy-transfer slices.")
                .defineInRange("electrodeTransferRate", DEFAULT_ELECTRODE_TRANSFER_RATE, 0, Integer.MAX_VALUE);
        ELECTROLYTE_FLUID_LIST = builder
                .comment("Valid electrolyte fluids for Big Battery. Format: fluidname:energyPerBlock. Un-namespaced fluid names use the zettaindustries namespace.")
                .defineList("electrolyteFluidList", List.of("sulfurousacid:" + DEFAULT_SULFUROUS_ACID_CAPACITY), value -> value instanceof String);

        builder.pop();
        SPEC = builder.build();
    }

    private BatteryConfig() {
    }
}
