package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.fluids.FluidUtil;

public final class BatteryModule {
    private BatteryModule() {
    }

    public static void register(IEventBus modBus) {
        BatteryBlocks.BLOCKS.register(modBus);
        BatteryItems.ITEMS.register(modBus);
        BatteryBlockEntities.BLOCK_ENTITY_TYPES.register(modBus);
        BatteryFluids.FLUID_TYPES.register(modBus);
        BatteryFluids.FLUIDS.register(modBus);
        modBus.addListener(BatteryModule::registerClientExtensions);
        modBus.addListener(BatteryModule::registerItemColors);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            private final ResourceLocation still = ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "block/battery/fluidacidstill");
            private final ResourceLocation flowing = ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "block/battery/fluidacidflowing");

            @Override
            public ResourceLocation getStillTexture() {
                return still;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flowing;
            }
        }, BatteryFluids.SULFUROUS_ACID_TYPE.get());
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColor color = (stack, tintIndex) -> {
            if (tintIndex != 1) return 0xFFFFFFFF;
            return FluidUtil.getFluidContained(stack)
                    .map(fluidStack -> IClientFluidTypeExtensions.of(fluidStack.getFluid()).getTintColor(fluidStack))
                    .orElse(0xFFFFFFFF);
        };
        event.getItemColors().register(color, BatteryItems.SULFUROUS_ACID_BUCKET.get());
    }
}
