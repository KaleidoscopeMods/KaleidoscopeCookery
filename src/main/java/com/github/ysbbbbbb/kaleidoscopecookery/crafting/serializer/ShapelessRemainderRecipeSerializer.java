package com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.ShapelessRemainderRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class ShapelessRemainderRecipeSerializer implements RecipeSerializer<ShapelessRemainderRecipe> {
    public static final MapCodec<ShapelessRemainderRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter(ShapelessRecipe::getGroup),
                    CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapelessRecipe::category),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.getResultItem(RegistryAccess.EMPTY)),
                    Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(
                            list -> {
                                Ingredient[] ingredients = list.toArray(Ingredient[]::new);
                                if (ingredients.length == 0) {
                                    return DataResult.error(() -> "No ingredients for shapeless remainder recipe");
                                }
                                if (ingredients.length > 9) {
                                    return DataResult.error(() -> "Too many ingredients for shapeless remainder recipe. The maximum is 9");
                                }
                                return DataResult.success(NonNullList.of(Ingredient.EMPTY, ingredients));
                            },
                            DataResult::success
                    ).forGetter(ShapelessRecipe::getIngredients),
                    ItemStack.STRICT_CODEC.fieldOf("remainder").forGetter(ShapelessRemainderRecipe::getRemainder),
                    Codec.INT.optionalFieldOf("remainder_count", 1).forGetter(ShapelessRemainderRecipe::getRemainderCount)
            ).apply(instance, ShapelessRemainderRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRemainderRecipe> STREAM_CODEC = StreamCodec.of(
            ShapelessRemainderRecipeSerializer::toNetwork,
            ShapelessRemainderRecipeSerializer::fromNetwork
    );

    @Override
    public MapCodec<ShapelessRemainderRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ShapelessRemainderRecipe> streamCodec() {
        return STREAM_CODEC;
    }

    private static ShapelessRemainderRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
        String group = buf.readUtf();
        CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
        int size = buf.readVarInt();
        NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
        ingredients.replaceAll(ignored -> Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        ItemStack remainder = ItemStack.STREAM_CODEC.decode(buf);
        int remainderCount = buf.readVarInt();
        return new ShapelessRemainderRecipe(group, category, result, ingredients, remainder, remainderCount);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buf, ShapelessRemainderRecipe recipe) {
        buf.writeUtf(recipe.getGroup());
        buf.writeEnum(recipe.category());
        buf.writeVarInt(recipe.getIngredients().size());
        for (Ingredient ingredient : recipe.getIngredients()) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
        ItemStack.STREAM_CODEC.encode(buf, recipe.getResultItem(RegistryAccess.EMPTY));
        ItemStack.STREAM_CODEC.encode(buf, recipe.getRemainder());
        buf.writeVarInt(recipe.getRemainderCount());
    }
}
