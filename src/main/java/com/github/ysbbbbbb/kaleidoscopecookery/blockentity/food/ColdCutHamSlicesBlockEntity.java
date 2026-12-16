package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.food;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ColdCutHamSlicesBlockEntity extends BaseBlockEntity {
    public ColdCutHamSlicesBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.COLD_CUT_HAM_SLICES_BE.get(), pos, state);
    }
}
