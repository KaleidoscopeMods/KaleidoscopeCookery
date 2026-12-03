package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser.StockpotDispenseBehavior.DEFAULT_BEHAVIOR;

public record TakeoutBehavior(@Nullable DispenseItemBehavior oldBehavior) implements DispenseItemBehavior {
    @Override
    public @NotNull ItemStack dispense(BlockSource source, @NotNull ItemStack stack) {
        Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
        BlockPos potPos = source.getPos().relative(facing);

        ServerLevel level = source.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(potPos);

        ItemStack product;
        if (blockEntity instanceof StockpotBlockEntity stockpot) {
            product = stockpot.takeOutProductByDispenser(level, stack);
        } else if (blockEntity instanceof PotBlockEntity pot) {
            product = pot.takeOutProductByDispenser(level, stack);
            if (product.isEmpty() && stack.is(TagMod.KITCHEN_SHOVEL)) {
                level.levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, source.getPos(), 0);
                return stack;
            }
        } else {
            return fallback(source, stack);
        }

        if (product.isEmpty()) {
            return fallback(source, stack);
        }

        BlockPos targetPos = potPos.relative(facing);
        ItemStack remaining = product;
        BlockEntity target = level.getBlockEntity(targetPos);
        if (target != null) {
            remaining = target.getCapability(ForgeCapabilities.ITEM_HANDLER, facing.getOpposite())
                    .map(handler -> ItemHandlerHelper.insertItemStacked(handler, product, false))
                    .orElse(product);
        }
        if (!remaining.isEmpty()) {
            Block.popResource(level, targetPos, remaining);
        }
        playSuccessEffects(source, facing);
        return stack;
    }

    private ItemStack fallback(BlockSource source, ItemStack stack) {
        if (this.oldBehavior != null) {
            return this.oldBehavior.dispense(source, stack);
        }
        return DEFAULT_BEHAVIOR.dispense(source, stack);
    }

    private static void playSuccessEffects(BlockSource source, Direction facing) {
        ServerLevel level = source.getLevel();
        level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.getPos(), 0);
        level.levelEvent(LevelEvent.PARTICLES_SHOOT, source.getPos(), facing.get3DDataValue());
    }
}
