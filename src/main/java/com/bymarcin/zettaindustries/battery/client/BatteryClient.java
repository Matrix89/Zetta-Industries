package com.bymarcin.zettaindustries.battery.client;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.BatteryFluids;
import com.bymarcin.zettaindustries.battery.BatteryItems;
import com.bymarcin.zettaindustries.battery.BatteryMenus;
import com.bymarcin.zettaindustries.battery.client.model.BatteryGlassConnectedModel;
import com.bymarcin.zettaindustries.battery.client.screen.BatteryControllerScreen;
import com.bymarcin.zettaindustries.battery.client.screen.BatteryPowerTapScreen;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidUtil;

@EventBusSubscriber(modid = ZettaIndustries.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BatteryClient {
    private BatteryClient() {
    }

    @SubscribeEvent
    public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "battery_glass_connected"), BatteryGlassConnectedModel.LOADER);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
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

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColor color = (stack, tintIndex) -> {
            if (tintIndex != 1) return 0xFFFFFFFF;
            return FluidUtil.getFluidContained(stack)
                    .map(fluidStack -> IClientFluidTypeExtensions.of(fluidStack.getFluid()).getTintColor(fluidStack))
                    .orElse(0xFFFFFFFF);
        };
        event.getItemColors().register(color, BatteryItems.SULFUROUS_ACID_BUCKET.get());
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(BatteryMenus.BATTERY_CONTROLLER.get(), BatteryControllerScreen::new);
        event.register(BatteryMenus.BATTERY_POWER_TAP.get(), BatteryPowerTapScreen::new);
    }
}
