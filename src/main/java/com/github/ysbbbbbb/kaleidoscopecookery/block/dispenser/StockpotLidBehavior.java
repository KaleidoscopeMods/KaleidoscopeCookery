package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import org.jetbrains.annotations.NotNull;

import static com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.StockpotDispenseBehavior.DEFAULT_BEHAVIOR;

public class StockpotLidBehavior implements DispenseItemBehavior {
    @Override
    public @NotNull ItemStack dispense(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.pos().relative(facing);
        ServerLevel level = source.level();

        if (level.getBlockEntity(potPos) instanceof StockpotBlockEntity stockpot
            && stockpot.putLidByDispenser(level, stack)) {
            level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.pos(), 0);
            level.levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, source.pos(), facing.get3DDataValue());
            return stack;
        }

        return DEFAULT_BEHAVIOR.dispense(source, stack);
    }
}
