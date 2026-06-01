package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BatteryItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ZettaIndustries.MOD_ID);

    public static final DeferredItem<BlockItem> BATTERY_WALL = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_WALL);
    public static final DeferredItem<BlockItem> BATTERY_POWER_TAP = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_POWER_TAP);
    public static final DeferredItem<BlockItem> BATTERY_GLASS = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_GLASS);
    public static final DeferredItem<BlockItem> BATTERY_ELECTRODE = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_ELECTRODE);
    public static final DeferredItem<BlockItem> BATTERY_CONTROLLER = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_CONTROLLER);
    public static final DeferredItem<BlockItem> BATTERY_COMPUTER_PORT = ITEMS.registerSimpleBlockItem(BatteryBlocks.BATTERY_COMPUTER_PORT);
    public static final DeferredItem<BlockItem> GRAPHITE_BLOCK = ITEMS.registerSimpleBlockItem(BatteryBlocks.GRAPHITE_BLOCK);
    public static final DeferredItem<BlockItem> SULFUR_BLOCK = ITEMS.registerSimpleBlockItem(BatteryBlocks.SULFUR_BLOCK);

    public static final DeferredItem<BucketItem> SULFUROUS_ACID_BUCKET = ITEMS.register(
            "sulfurousacid_bucket",
            () -> new BucketItem(BatteryFluids.SULFUROUS_ACID.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1))
    );

    private BatteryItems() {
    }
}
