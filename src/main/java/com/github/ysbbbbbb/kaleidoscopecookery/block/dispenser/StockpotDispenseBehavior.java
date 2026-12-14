package com.github.ysbbbbbb.kaleidoscopecookery.block.dispenser;

import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.google.common.collect.Sets;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.Set;

public final class StockpotDispenseBehavior {
    public static final DefaultDispenseItemBehavior DEFAULT_BEHAVIOR = new DefaultDispenseItemBehavior();
    /**
     * 容器取出
     */
    private static final Item[] CARRIERS = new Item[]{
            Items.BOWL,
            Items.FLOWER_POT
    };
    /**
     * 五种糖葫芦取出
     */
    private static final Item[] SKEWERS = new Item[]{
            ModItems.GLOW_BERRY_SKEWER.get(),
            ModItems.SWEET_BERRY_SKEWER.get(),
            ModItems.CHORUS_FRUIT_SKEWER.get(),
            ModItems.APPLE_SKEWER.get(),
            ModItems.CATERPILLAR_SKEWER.get()
    };

    public static void register() {
        // 所有已注册汤底的物品
        Set<Item> registeredSoupItems = Sets.newHashSet();
        for (ISoupBase soupBase : SoupBaseManager.getAllSoupBases().values()) {
            ItemStack displayStack = soupBase.getDisplayStack();
            if (displayStack.isEmpty()) {
                continue;
            }
            Item item = displayStack.getItem();
            if (registeredSoupItems.add(item)) {
                DispenseItemBehavior oldBehavior = DispenserBlock.DISPENSER_REGISTRY.get(item);
                DispenserBlock.registerBehavior(item, new SoupBaseBehavior(oldBehavior));
            }
        }

        // 碗、花盆等容器取出
        for (Item carrier : CARRIERS) {
            DispenseItemBehavior oldBehavior = DispenserBlock.DISPENSER_REGISTRY.get(carrier);
            DispenserBlock.registerBehavior(carrier, new TakeoutBehavior(oldBehavior));
        }

        // 锅盖盖上
        Item stockpotLid = ModItems.STOCKPOT_LID.get();
        DispenserBlock.registerBehavior(stockpotLid, new StockpotLidBehavior());

        // 糖葫芦果串
        TakeoutBehavior skewerBehavior = new TakeoutBehavior(null);
        for (Item skewer : SKEWERS) {
            DispenserBlock.registerBehavior(skewer, skewerBehavior);
        }
    }
}
