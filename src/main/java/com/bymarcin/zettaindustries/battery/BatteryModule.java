package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.client.screen.BatteryControllerScreen;
import com.bymarcin.zettaindustries.battery.client.screen.BatteryPowerTapScreen;
import com.bymarcin.zettaindustries.battery.network.PowerTapSettingsPayload;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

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
        modBus.addListener(BatteryModule::registerClientExtensions);
        modBus.addListener(BatteryModule::registerItemColors);
        modBus.addListener(BatteryModule::registerMenuScreens);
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
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(PowerTapSettingsPayload.TYPE, PowerTapSettingsPayload.STREAM_CODEC, PowerTapSettingsPayload::handle);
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

    private static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(BatteryMenus.BATTERY_CONTROLLER.get(), BatteryControllerScreen::new);
        event.register(BatteryMenus.BATTERY_POWER_TAP.get(), BatteryPowerTapScreen::new);
    }
}
