package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class BatteryFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(
            NeoForgeRegistries.Keys.FLUID_TYPES,
            ZettaIndustries.MOD_ID
    );
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(
            Registries.FLUID,
            ZettaIndustries.MOD_ID
    );

    public static final DeferredHolder<FluidType, FluidType> SULFUROUS_ACID_TYPE = FLUID_TYPES.register(
            "sulfurousacid",
            () -> new FluidType(FluidType.Properties.create().density(1100).viscosity(1000))
    );

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SULFUROUS_ACID = FLUIDS.register(
            "sulfurousacid",
            () -> new BaseFlowingFluid.Source(sulfurousAcidProperties())
    );

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> SULFUROUS_ACID_FLOWING = FLUIDS.register(
            "sulfurousacid_flowing",
            () -> new BaseFlowingFluid.Flowing(sulfurousAcidProperties())
    );

    private BatteryFluids() {
    }

    private static BaseFlowingFluid.Properties sulfurousAcidProperties() {
        return new BaseFlowingFluid.Properties(
                SULFUROUS_ACID_TYPE::get,
                SULFUROUS_ACID::get,
                SULFUROUS_ACID_FLOWING::get
        ).block(BatteryBlocks.SULFUROUS_ACID::get).bucket(BatteryItems.SULFUROUS_ACID_BUCKET::get);
    }
}
