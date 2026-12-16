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
import org.jetbrains.annotations.Nullable;

import static com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.StockpotDispenseBehavior.DEFAULT_BEHAVIOR;

public record SoupBaseBehavior(@Nullable DispenseItemBehavior oldBehavior) implements DispenseItemBehavior {
    @Override
    public @NotNull ItemStack dispense(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.pos().relative(facing);
        ServerLevel level = source.level();

        if (!(level.getBlockEntity(potPos) instanceof StockpotBlockEntity stockpot)) {
            if (this.oldBehavior != null) {
                return this.oldBehavior.dispense(source, stack);
            }
            return DEFAULT_BEHAVIOR.dispense(source, stack);
        }

        ItemStack returnContainer = stockpot.addSoupBaseByDispenser(level, stack);
        if (returnContainer != null) {
            playSuccessEffects(source, facing);
            if (returnContainer.isEmpty()) {
                stack.shrink(1);
                return stack;
            }
            if (stack.getCount() == 1) {
                return returnContainer;
            }
            stack.shrink(1);
            ItemStack remainder = source.blockEntity().insertItem(returnContainer.copy());
            if (!remainder.isEmpty()) {
                DEFAULT_BEHAVIOR.dispense(source, remainder);
            }
            return stack;
        }

        if (this.oldBehavior != null) {
            return this.oldBehavior.dispense(source, stack);
        }
        return DEFAULT_BEHAVIOR.dispense(source, stack);
    }

    private void playSuccessEffects(BlockSource source, Direction facing) {
        ServerLevel level = source.level();
        level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.pos(), 0);
        level.levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, source.pos(), facing.get3DDataValue());
    }
}
