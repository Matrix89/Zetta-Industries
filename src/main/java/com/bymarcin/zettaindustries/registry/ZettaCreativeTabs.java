package com.bymarcin.zettaindustries.registry;

import com.bymarcin.zettaindustries.ZettaIndustries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ZettaCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB,
            ZettaIndustries.MOD_ID
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.zettaindustries.main"))
                    .icon(() -> new ItemStack(Items.REDSTONE_TORCH))
                    .displayItems((parameters, output) -> output.accept(ZettaItems.VARIABLE_REDSTONE_EMITTER.get()))
                    .build()
    );

    private ZettaCreativeTabs() {
    }
}
