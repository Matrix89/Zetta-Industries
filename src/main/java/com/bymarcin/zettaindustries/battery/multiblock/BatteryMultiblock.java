package com.bymarcin.zettaindustries.battery.multiblock;

import com.bymarcin.zettaindustries.battery.BatteryElectrolytes;
import com.bymarcin.zettaindustries.battery.block.BatteryControllerBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryGlassBlock;
import com.bymarcin.zettaindustries.battery.block.BatteryWallBlock;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryComputerPortBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartPosition;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPartRole;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.network.BatteryPayloads;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class BatteryMultiblock {
    private final BatteryPartCollection parts;
    private final BatteryBounds bounds;
    private final BlockPos referencePosition;
    private boolean assembled;

    public BatteryMultiblock(BatteryPartCollection parts, BatteryBounds bounds) {
        this.parts = parts;
        this.bounds = bounds;
        this.referencePosition = parts.positions().stream()
                .min(Comparator.comparingInt((BlockPos pos) -> pos.getX())
                        .thenComparingInt(pos -> pos.getY())
                        .thenComparingInt(pos -> pos.getZ()))
                .orElseThrow();
    }

    public BatteryPartCollection parts() {
        return parts;
    }

    public BatteryBounds bounds() {
        return bounds;
    }

    public BlockPos referencePosition() {
        return referencePosition;
    }

    public boolean contains(BlockPos pos) {
        return parts.contains(pos);
    }

    public boolean isAssembled() {
        return assembled;
    }

    public void assemble(Level level) {
        assembled = true;
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            part.clearLastValidationError();
            part.setAssembled(true);
            updateAssembledVisual(level, part);
            if (!level.isClientSide && part instanceof BatteryPowerTapBlockEntity powerTap) {
                powerTap.recalculateTransferMax(level);
            }
        }
        if (!level.isClientSide) {
            controller().setCapacity(recalculateCapacity(level));
        }
    }

    public void disassemble(Level level) {
        assembled = false;
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            part.setAssembled(false);
            updateDisassembledVisual(level, part);
        }
    }

    public void serverTick(Level level, BatteryControllerBlockEntity controller) {
        if (level.isClientSide || !assembled) {
            return;
        }

        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            if (part instanceof BatteryPowerTapBlockEntity powerTap) {
                powerTap.pushEnergyToNeighbor(level);
            }
        }

        if (controller.shouldRunFourTickUpdate()) {
            BatteryPayloads.sendEnergyUpdateToOpenMenus(level.getServer(), controller);
            if (controller.updateCachedRedstoneSignal()) {
                notifyComputerPortNeighbors(level);
            }
        }
        controller.finishEnergyTick();
    }

    private void updateAssembledVisual(Level level, BatteryPartBlockEntity part) {
        if (part.getRole() == BatteryPartRole.CONTROLLER) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryControllerBlock.ON_OFF, true));
        } else if (part.getRole() == BatteryPartRole.GLASS) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryGlassBlock.CONNECTIONS, glassConnections(part.getBlockPos())));
        } else if (part.getRole() == BatteryPartRole.WALL) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryWallBlock.SIDE, wallShape(part.getBlockPos())));
        }
    }

    private void updateDisassembledVisual(Level level, BatteryPartBlockEntity part) {
        if (part.getRole() == BatteryPartRole.CONTROLLER) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryControllerBlock.ON_OFF, false));
        } else if (part.getRole() == BatteryPartRole.GLASS) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryGlassBlock.CONNECTIONS, 0));
        } else if (part.getRole() == BatteryPartRole.WALL) {
            setBlockState(level, part, part.getBlockState().setValue(BatteryWallBlock.SIDE, BatteryWallBlock.CasingShape.CASING_METADATA_BASE));
        }
    }

    public long recalculateCapacity(Level level) {
        long capacity = 0L;
        for (BlockPos mutablePos : BlockPos.betweenClosed(bounds.min(), bounds.max())) {
            BlockPos pos = mutablePos.immutable();
            if (bounds.classify(pos) == BatteryPartPosition.INTERIOR) {
                capacity = Math.addExact(capacity, BatteryElectrolytes.getElectrolyteValue(level, pos));
            }
        }
        return capacity;
    }

    public BatteryControllerBlockEntity controller() {
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            if (part instanceof BatteryControllerBlockEntity controller) {
                return controller;
            }
        }
        throw new IllegalStateException("Assembled Big Battery has no controller");
    }

    private void notifyComputerPortNeighbors(Level level) {
        for (BatteryPartBlockEntity part : parts.blockEntities()) {
            if (part instanceof BatteryComputerPortBlockEntity) {
                BlockPos pos = part.getBlockPos();
                Block block = part.getBlockState().getBlock();
                level.updateNeighborsAt(pos, block);
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    level.updateNeighborsAt(pos.relative(direction), block);
                }
            }
        }
    }

    private int glassConnections(BlockPos pos) {
        Direction firstNegative = Direction.WEST;
        Direction firstPositive = Direction.EAST;
        Direction secondNegative = Direction.DOWN;
        Direction secondPositive = Direction.UP;

        if (pos.getX() == bounds.min().getX() || pos.getX() == bounds.max().getX()) {
            firstNegative = Direction.NORTH;
            firstPositive = Direction.SOUTH;
        } else if (pos.getY() == bounds.max().getY()) {
            secondNegative = Direction.NORTH;
            secondPositive = Direction.SOUTH;
        }

        int connections = 0;
        connections |= glassConnectionBit(pos, firstNegative, 1);
        connections |= glassConnectionBit(pos, firstPositive, 2);
        connections |= glassConnectionBit(pos, secondNegative, 8);
        connections |= glassConnectionBit(pos, secondPositive, 4);
        return connections;
    }

    private int glassConnectionBit(BlockPos pos, Direction direction, int bit) {
        BatteryPartBlockEntity neighbor = parts.get(pos.relative(direction));
        return neighbor != null && neighbor.getRole() == BatteryPartRole.GLASS ? bit : 0;
    }

    private BatteryWallBlock.CasingShape wallShape(BlockPos pos) {
        boolean xExtreme = pos.getX() == bounds.min().getX() || pos.getX() == bounds.max().getX();
        boolean yExtreme = pos.getY() == bounds.min().getY() || pos.getY() == bounds.max().getY();
        boolean zExtreme = pos.getZ() == bounds.min().getZ() || pos.getZ() == bounds.max().getZ();
        int extremes = (xExtreme ? 1 : 0) + (yExtreme ? 1 : 0) + (zExtreme ? 1 : 0);

        if (extremes == 3) {
            return BatteryWallBlock.CasingShape.CASING_CORNER;
        }
        if (extremes == 2 && !xExtreme) {
            return BatteryWallBlock.CasingShape.CASING_EASTWEST;
        }
        if (extremes == 2 && !zExtreme) {
            return BatteryWallBlock.CasingShape.CASING_NORTHSOUTH;
        }
        if (extremes == 2) {
            return BatteryWallBlock.CasingShape.CASING_VERTICAL;
        }
        if (extremes == 1) {
            return BatteryWallBlock.CasingShape.CASING_CENTER;
        }
        return BatteryWallBlock.CasingShape.CASING_METADATA_BASE;
    }

    private void setBlockState(Level level, BatteryPartBlockEntity part, BlockState state) {
        if (part.getBlockState().equals(state)) {
            return;
        }

        level.setBlock(part.getBlockPos(), state, Block.UPDATE_CLIENTS);
        part.setChanged();
    }
}
