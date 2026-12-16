package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class StockpotInputHandler implements IItemHandler {
    private final StockpotBlockEntity stockpot;

    public StockpotInputHandler(StockpotBlockEntity stockpot) {
        this.stockpot = stockpot;
    }

    @Override
    public int getSlots() {
        return StockpotRecipe.RECIPES_SIZE;
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= this.stockpot.getInputs().size()) {
            return ItemStack.EMPTY;
        }
        return this.stockpot.getInputs().get(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= this.stockpot.getInputs().size()) {
            return stack;
        }
        if (!this.stockpot.canInsertIngredient(stack)) {
            return stack;
        }
        if (!this.stockpot.getInputs().get(slot).isEmpty()) {
            return stack;
        }
        if (!simulate) {
            this.stockpot.insertIngredient(slot, stack);
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(1);
        return remainder.isEmpty() ? ItemStack.EMPTY : remainder;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot >= 0 && slot < this.stockpot.getInputs().size() && this.stockpot.canInsertIngredient(stack);
    }
}
