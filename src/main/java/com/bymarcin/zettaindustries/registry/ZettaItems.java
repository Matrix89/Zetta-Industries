package com.bymarcin.zettaindustries.registry;

import com.bymarcin.zettaindustries.ZettaIndustries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ZettaItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ZettaIndustries.MOD_ID);

    public static final DeferredItem<Item> LOGO = ITEMS.registerSimpleItem("logo", new Item.Properties().stacksTo(1));

    public static final DeferredItem<BlockItem> VARIABLE_REDSTONE_EMITTER = ITEMS.registerSimpleBlockItem(
            ZettaBlocks.VARIABLE_REDSTONE_EMITTER
    );

    private ZettaItems() {
    }
}
