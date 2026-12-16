package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class PotInputHandler implements IItemHandler {
    private final PotBlockEntity pot;

    public PotInputHandler(PotBlockEntity pot) {
        this.pot = pot;
    }

    @Override
    public int getSlots() {
        return PotRecipe.RECIPES_SIZE;
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= this.pot.getInputs().size()) {
            return ItemStack.EMPTY;
        }
        return this.pot.getInputs().get(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= this.pot.getInputs().size()) {
            return stack;
        }
        if (this.pot.canInsertOil(stack)) {
            if (!simulate && this.pot.getLevel() != null) {
                this.pot.insertOilByAutomation(this.pot.getLevel());
            }
            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder.isEmpty() ? ItemStack.EMPTY : remainder;
        }
        if (!this.pot.canInsertIngredient(stack)) {
            return stack;
        }
        if (!this.pot.getInputs().get(slot).isEmpty()) {
            return stack;
        }
        if (!simulate) {
            this.pot.insertIngredient(slot, stack);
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
        return slot >= 0 && slot < this.pot.getInputs().size()
               && (this.pot.canInsertOil(stack) || this.pot.canInsertIngredient(stack));
    }
}
