package com.github.ysbbbbbb.kaleidoscopecookery.datagen.recipe;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.ShapelessRemainderRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;

import javax.annotation.Nullable;

public record ShapelessRemainderFinishedRecipe(
        RecipeOutput delegate,
        Item remainder,
        int remainderCount
) implements RecipeOutput {
    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
        if (recipe instanceof ShapelessRecipe shapeless) {
            ShapelessRemainderRecipe remainderRecipe = new ShapelessRemainderRecipe(
                    shapeless.getGroup(),
                    shapeless.category(),
                    shapeless.getResultItem(null),
                    shapeless.getIngredients(),
                    new ItemStack(this.remainder),
                    this.remainderCount
            );
            this.delegate.accept(id, remainderRecipe, advancement, conditions);
        } else {
            this.delegate.accept(id, recipe, advancement, conditions);
        }
    }

    @Override
    public Advancement.Builder advancement() {
        return this.delegate.advancement();
    }
}
