package com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.FruitBasketBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class FruitBasketHandler extends ItemStackHandler {
    private final FruitBasketBlockEntity blockEntity;

    public FruitBasketHandler(FruitBasketBlockEntity blockEntity) {
        super(8);
        this.blockEntity = blockEntity;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems() && !stack.is(ModItems.TRANSMUTATION_LUNCH_BAG.get());
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.blockEntity.refresh();
    }
}
