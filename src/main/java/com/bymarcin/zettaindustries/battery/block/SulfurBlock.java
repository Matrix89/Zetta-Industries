package com.bymarcin.zettaindustries.battery.block;

import com.bymarcin.zettaindustries.battery.BatteryBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class SulfurBlock extends Block {
    public SulfurBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
        return direction == Direction.UP;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos.above()).is(Blocks.FIRE)) {
            return;
        }

        for (int x = pos.getX() - 1; x <= pos.getX() + 1; x++) {
            for (int z = pos.getZ() - 1; z <= pos.getZ() + 1; z++) {
                BlockPos target = new BlockPos(x, pos.getY(), z);
                if (level.getFluidState(target).is(Fluids.WATER) && level.getFluidState(target).isSource()) {
                    level.setBlock(target, BatteryBlocks.SULFUROUS_ACID.get().defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }

        level.removeBlock(pos, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.zettaindustries.sulfur1"));
    }
}
