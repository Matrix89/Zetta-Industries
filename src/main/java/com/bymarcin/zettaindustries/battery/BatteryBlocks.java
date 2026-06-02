package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.block.BatteryComputerPortBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryControllerBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryElectrodeBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryGlassBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryPowerTapBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryWallBlock;
import com.bymarcin.zettaindustries.battery.block.GraphiteBlock;
import com.bymarcin.zettaindustries.battery.block.SulfurBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BatteryBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ZettaIndustries.MOD_ID);

    public static final DeferredBlock<BatteryWallBlock> BATTERY_WALL = BLOCKS.registerBlock(
            "batterywall",
            BatteryWallBlock::new,
            batteryPartProperties()
    );

    public static final DeferredBlock<BatteryPowerTapBlock> BATTERY_POWER_TAP = BLOCKS.registerBlock(
            "batterypowertap",
            BatteryPowerTapBlock::new,
            batteryPartProperties()
    );

    public static final DeferredBlock<BatteryGlassBlock> BATTERY_GLASS = BLOCKS.registerBlock(
            "batteryglass",
            BatteryGlassBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F, 6.0F).sound(SoundType.GLASS).noOcclusion()
    );

    public static final DeferredBlock<BatteryElectrodeBlock> BATTERY_ELECTRODE = BLOCKS.registerBlock(
            "batteryelectrode",
            BatteryElectrodeBlock::new,
            batteryPartProperties()
    );

    public static final DeferredBlock<BatteryControllerBlock> BATTERY_CONTROLLER = BLOCKS.registerBlock(
            "batterycontroller",
            BatteryControllerBlock::new,
            batteryPartProperties()
    );

    public static final DeferredBlock<BatteryComputerPortBlock> BATTERY_COMPUTER_PORT = BLOCKS.registerBlock(
            "batterycomputerport",
            BatteryComputerPortBlock::new,
            batteryPartProperties()
    );

    public static final DeferredBlock<GraphiteBlock> GRAPHITE_BLOCK = BLOCKS.registerBlock(
            "blockgraphite",
            GraphiteBlock::new,
            BlockBehaviour.Properties.of().strength(5.0F, 6.0F).sound(SoundType.STONE)
    );

    public static final DeferredBlock<SulfurBlock> SULFUR_BLOCK = BLOCKS.registerBlock(
            "sulfurblock",
            SulfurBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F, 6.0F).sound(SoundType.STONE).randomTicks()
    );

    public static final DeferredBlock<LiquidBlock> SULFUROUS_ACID = BLOCKS.registerBlock(
            "sulfurousacid",
            properties -> new LiquidBlock(BatteryFluids.SULFUROUS_ACID.get(), properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .replaceable()
                    .noCollission()
                    .strength(100.0F)
                    .pushReaction(PushReaction.DESTROY)
                    .noLootTable()
                    .liquid()
                    .sound(SoundType.EMPTY)
    );

    private BatteryBlocks() {
    }

    private static BlockBehaviour.Properties batteryPartProperties() {
        return BlockBehaviour.Properties.of().strength(3.0F, 6.0F).sound(SoundType.METAL);
    }
}
