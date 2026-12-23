package com.salvo.metallurgical.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.salvo.metallurgical.common.recipe.input.FurnaceMeltingRecipeInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import net.neoforged.neoforge.fluids.FluidStack;

public record FurnaceMeltingRecipe(NonNullList<Ingredient> ingredients, FluidStack outputFluidStack, int meltingTime, float experience) implements Recipe<FurnaceMeltingRecipeInput>
{
    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return ingredients;
    }

    @Override
    public boolean matches(FurnaceMeltingRecipeInput furnaceMeltingRecipeInput, Level level)
    {
        if (level.isClientSide) return false;

        NonNullList<ItemStack> nonEmptyItems = NonNullList.create();
        for (ItemStack inputItem : furnaceMeltingRecipeInput.inputItems())
        {
            if (!inputItem.isEmpty()) nonEmptyItems.add(inputItem);
        }

        return RecipeMatcher.findMatches(nonEmptyItems, ingredients) != null;
    }

    @Override
    public ItemStack assemble(FurnaceMeltingRecipeInput furnaceMeltingRecipeInput, HolderLookup.Provider provider) { return null; }

    @Override
    public boolean canCraftInDimensions(int i, int i1) { return true; }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) { return null; }

    // -----------------------------
    // serializing
    // -----------------------------
    public static class Serializer implements RecipeSerializer<FurnaceMeltingRecipe>
    {
        private static final MapCodec<FurnaceMeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(recipeInstance -> recipeInstance.group(
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").xmap((ingredients) ->
                {
                    NonNullList<Ingredient> nonNullIngredients = NonNullList.create();
                    nonNullIngredients.addAll(ingredients);
                    return nonNullIngredients;
                }, ingredients -> ingredients).forGetter(FurnaceMeltingRecipe::ingredients),
                FluidStack.CODEC.fieldOf("result").forGetter(FurnaceMeltingRecipe::outputFluidStack),
                Codec.INT.optionalFieldOf("melting_time", 200).forGetter(FurnaceMeltingRecipe::meltingTime),
                Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(FurnaceMeltingRecipe::experience)
        ).apply(recipeInstance, FurnaceMeltingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, FurnaceMeltingRecipe> STREAM_CODEC = StreamCodec.of(FurnaceMeltingRecipe::toNetwork, FurnaceMeltingRecipe::fromNetwork);

        @Override
        public MapCodec<FurnaceMeltingRecipe> codec() { return CODEC; }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FurnaceMeltingRecipe> streamCodec() { return STREAM_CODEC; }
    }

    private static FurnaceMeltingRecipe fromNetwork(RegistryFriendlyByteBuf buffer)
    {
        int i = buffer.readVarInt();
        NonNullList<Ingredient> ingredientsIn = NonNullList.withSize(i, Ingredient.of());
        ingredientsIn.replaceAll((ignored) -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
        FluidStack outputFluidIn = FluidStack.STREAM_CODEC.decode(buffer);
        int meltingTime = buffer.readVarInt();
        float experience = buffer.readFloat();

        return new FurnaceMeltingRecipe(ingredientsIn, outputFluidIn, meltingTime, experience);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, FurnaceMeltingRecipe recipe)
    {
        buffer.writeVarInt(recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients)
        {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
        }
        FluidStack.STREAM_CODEC.encode(buffer, recipe.outputFluidStack);
        buffer.writeVarInt(recipe.meltingTime);
        buffer.writeFloat(recipe.experience);
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return MetallurgicalRecipes.BRICK_FURNACE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType()
    {
        return MetallurgicalRecipes.FURNACE_MELTING.get();
    }
}
