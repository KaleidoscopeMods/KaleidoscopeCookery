package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;

public final class PotDispenseBehavior {
    public static void register() {
        Item kitchenShovel = ModItems.KITCHEN_SHOVEL.get();
        DispenseItemBehavior oldBehavior = DispenserBlock.DISPENSER_REGISTRY.get(kitchenShovel);
        DispenserBlock.registerBehavior(kitchenShovel, new TakeoutBehavior(oldBehavior));
    }
}
