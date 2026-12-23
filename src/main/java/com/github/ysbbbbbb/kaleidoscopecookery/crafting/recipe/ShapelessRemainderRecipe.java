package com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * 合成后按指定数量返还容器物品的无序工作台配方
 */
public class ShapelessRemainderRecipe extends ShapelessRecipe {
    private final ItemStack remainder;
    private final int remainderCount;

    public ShapelessRemainderRecipe(ResourceLocation id, String group, CraftingBookCategory category,
                                    ItemStack result, NonNullList<Ingredient> ingredients,
                                    ItemStack remainder, int remainderCount) {
        super(id, group, category, result, ingredients);
        this.remainder = remainder;
        this.remainderCount = remainderCount;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(container);
        if (this.remainder.isEmpty() || this.remainderCount <= 0) {
            return remaining;
        }
        // 将前 n 个空位变成所设置的遗留物
        int left = this.remainderCount;
        for (int i = 0; i < remaining.size() && left > 0; i++) {
            if (remaining.get(i).isEmpty() && !container.getItem(i).isEmpty()) {
                remaining.set(i, this.remainder.copy());
                left--;
            }
        }
        return remaining;
    }

    public ItemStack getRemainder() {
        return remainder;
    }

    public int getRemainderCount() {
        return remainderCount;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SHAPELESS_REMAINDER_SERIALIZER.get();
    }
}
