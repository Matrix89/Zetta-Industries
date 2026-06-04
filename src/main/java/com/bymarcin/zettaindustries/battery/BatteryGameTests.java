package com.bymarcin.zettaindustries.battery;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.block.BatteryControllerBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryPowerTapBlock;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ZettaIndustries.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BatteryGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final int SIZE_X = 3;
    private static final int SIZE_Y = 4;
    private static final int SIZE_Z = 4;
    private static final BlockPos CONTROLLER_POS = new BlockPos(0, 1, 1);
    private static final BlockPos POWER_TAP_POS = new BlockPos(1, 3, 1);
    private static final BlockPos LOWER_ELECTRODE_POS = new BlockPos(1, 1, 1);
    private static final BlockPos UPPER_ELECTRODE_POS = new BlockPos(1, 2, 1);
    private static final BlockPos ELECTROLYTE_POS = new BlockPos(1, 1, 2);

    private BatteryGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void minimumBatteryAssembles(GameTestHelper helper) {
        buildMinimumBattery(helper, true);

        helper.succeedWhen(() -> {
            BatteryControllerBlockEntity controller = helper.getBlockEntity(CONTROLLER_POS);
            assertTrue(controller.isAssembled(), "Controller should be assembled", helper);
            assertEquals(BatteryConfig.DEFAULT_SULFUROUS_ACID_CAPACITY, controller.getCapacity(), "Capacity should come from one sulfurous acid source", helper);
            helper.assertBlockProperty(CONTROLLER_POS, BatteryControllerBlock.ON_OFF, true);
        });
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void invalidInteriorRejectsAssembly(GameTestHelper helper) {
        buildMinimumBattery(helper, false);
        helper.setBlock(ELECTROLYTE_POS, Blocks.STONE.defaultBlockState());

        helper.succeedWhen(() -> {
            BatteryControllerBlockEntity controller = helper.getBlockEntity(CONTROLLER_POS);
            assertFalse(controller.isAssembled(), "Controller should stay unassembled", helper);
            assertEquals(0L, controller.getCapacity(), "Invalid battery should not gain capacity", helper);
            BatteryPartBlockEntity wall = helper.getBlockEntity(new BlockPos(0, 0, 0));
            assertTrue(wall.getLastValidationError() != null && !wall.getLastValidationError().isBlank(), "Invalid structure should record a validation error", helper);
            IEnergyStorage capability = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(POWER_TAP_POS), Direction.UP);
            assertTrue(capability == null, "Unassembled tap should not expose energy capability", helper);
        });
    }

    @GameTest(template = EMPTY_TEMPLATE, timeoutTicks = 40)
    public static void powerTapEnergyCapabilityTransfersWithinLimit(GameTestHelper helper) {
        buildMinimumBattery(helper, true);

        helper.succeedWhen(() -> {
            BatteryControllerBlockEntity controller = helper.getBlockEntity(CONTROLLER_POS);
            BatteryPowerTapBlockEntity powerTap = helper.getBlockEntity(POWER_TAP_POS);
            assertTrue(controller.isAssembled(), "Battery should assemble before capability transfer", helper);
            assertEquals(BatteryConfig.DEFAULT_ELECTRODE_TRANSFER_RATE, powerTap.getTransferMax(), "Transfer max should come from one electrode/electrolyte adjacency", helper);

            powerTap.setTransfer(1_000);
            IEnergyStorage input = requireEnergyCapability(helper, Direction.UP);
            int received = input.receiveEnergy(5_000, false);
            assertEquals(1_000, received, "Input tap should clamp receive by current transfer", helper);
            assertEquals(1_000L, controller.getStoredEnergy(), "Received energy should be stored in the controller", helper);

            powerTap.setOutputMode();
            IEnergyStorage output = requireEnergyCapability(helper, Direction.UP);
            int extracted = output.extractEnergy(5_000, false);
            assertEquals(1_000, extracted, "Output tap should clamp extract by current transfer", helper);
            assertEquals(0L, controller.getStoredEnergy(), "Extracted energy should leave the controller", helper);
        });
    }

    private static void buildMinimumBattery(GameTestHelper helper, boolean includeElectrolyte) {
        for (int x = 0; x < SIZE_X; x++) {
            for (int y = 0; y < SIZE_Y; y++) {
                for (int z = 0; z < SIZE_Z; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (isInterior(pos)) {
                        helper.setBlock(pos, Blocks.AIR.defaultBlockState());
                    } else {
                        helper.setBlock(pos, exteriorState(pos));
                    }
                }
            }
        }

        helper.setBlock(LOWER_ELECTRODE_POS, BatteryBlocks.BATTERY_ELECTRODE.get().defaultBlockState());
        helper.setBlock(UPPER_ELECTRODE_POS, BatteryBlocks.BATTERY_ELECTRODE.get().defaultBlockState());
        if (includeElectrolyte) {
            helper.setBlock(ELECTROLYTE_POS, BatteryBlocks.SULFUROUS_ACID.get().defaultBlockState());
        }
    }

    private static BlockState exteriorState(BlockPos pos) {
        if (pos.equals(CONTROLLER_POS)) {
            return BatteryBlocks.BATTERY_CONTROLLER.get().defaultBlockState();
        }
        if (pos.equals(POWER_TAP_POS)) {
            return BatteryBlocks.BATTERY_POWER_TAP.get().defaultBlockState().setValue(BatteryPowerTapBlock.IO, BatteryPowerTapBlock.INPUT);
        }
        return BatteryBlocks.BATTERY_WALL.get().defaultBlockState();
    }

    private static boolean isInterior(BlockPos pos) {
        return pos.getX() > 0 && pos.getX() < SIZE_X - 1
                && pos.getY() > 0 && pos.getY() < SIZE_Y - 1
                && pos.getZ() > 0 && pos.getZ() < SIZE_Z - 1;
    }

    private static IEnergyStorage requireEnergyCapability(GameTestHelper helper, Direction side) {
        IEnergyStorage capability = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(POWER_TAP_POS), side);
        if (capability == null) {
            helper.fail("Assembled tap should expose energy capability", POWER_TAP_POS);
        }
        return capability;
    }

    private static void assertTrue(boolean condition, String message, GameTestHelper helper) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static void assertFalse(boolean condition, String message, GameTestHelper helper) {
        assertTrue(!condition, message, helper);
    }

    private static void assertEquals(long expected, long actual, String message, GameTestHelper helper) {
        if (expected != actual) {
            helper.fail(message + "; expected " + expected + ", got " + actual);
        }
    }
}
