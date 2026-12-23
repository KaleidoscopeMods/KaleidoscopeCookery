package com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.ShapelessRemainderRecipe;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public class ShapelessRemainderRecipeSerializer implements RecipeSerializer<ShapelessRemainderRecipe> {
    @Override
    public ShapelessRemainderRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        String group = GsonHelper.getAsString(json, "group", "");
        CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                GsonHelper.getAsString(json, "category", null),
                CraftingBookCategory.MISC
        );
        NonNullList<Ingredient> ingredients = itemsFromJson(GsonHelper.getAsJsonArray(json, "ingredients"));
        if (ingredients.isEmpty()) {
            throw new JsonParseException("No ingredients for shapeless remainder recipe");
        }
        if (ingredients.size() > 9) {
            throw new JsonParseException("Too many ingredients for shapeless remainder recipe. The maximum is 9");
        }
        ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
        ItemStack remainder = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "remainder"));
        int remainderCount = GsonHelper.getAsInt(json, "remainder_count", 1);
        return new ShapelessRemainderRecipe(recipeId, group, category, result, ingredients, remainder, remainderCount);
    }

    private static NonNullList<Ingredient> itemsFromJson(JsonArray array) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (int i = 0; i < array.size(); i++) {
            Ingredient ingredient = Ingredient.fromJson(array.get(i), false);
            if (!ingredient.isEmpty()) {
                list.add(ingredient);
            }
        }
        return list;
    }

    @Override
    public ShapelessRemainderRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buf) {
        String group = buf.readUtf();
        CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
        int size = buf.readVarInt();
        NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
        for (int i = 0; i < size; i++) {
            ingredients.set(i, Ingredient.fromNetwork(buf));
        }
        ItemStack result = buf.readItem();
        ItemStack remainder = buf.readItem();
        int remainderCount = buf.readVarInt();
        return new ShapelessRemainderRecipe(recipeId, group, category, result, ingredients, remainder, remainderCount);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, ShapelessRemainderRecipe recipe) {
        buf.writeUtf(recipe.getGroup());
        buf.writeEnum(recipe.category());
        buf.writeVarInt(recipe.getIngredients().size());
        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredient.toNetwork(buf);
        }
        buf.writeItem(recipe.getResultItem(RegistryAccess.EMPTY));
        buf.writeItem(recipe.getRemainder());
        buf.writeVarInt(recipe.getRemainderCount());
    }
}
