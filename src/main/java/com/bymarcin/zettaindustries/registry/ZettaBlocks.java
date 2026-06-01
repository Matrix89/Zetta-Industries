package com.bymarcin.zettaindustries.registry;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.block.VariableRedstoneEmitterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ZettaBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ZettaIndustries.MOD_ID);

    public static final DeferredBlock<VariableRedstoneEmitterBlock> VARIABLE_REDSTONE_EMITTER = BLOCKS.registerBlock(
            "variableredstoneemitter",
            VariableRedstoneEmitterBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F, 6.0F).sound(SoundType.METAL)
    );

    private ZettaBlocks() {
    }
}
