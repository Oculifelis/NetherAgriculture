package ru.netherdon.netheragriculture.recipes.furnace;

import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import ru.netherdon.netheragriculture.registries.NAItems;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import ru.netherdon.netheragriculture.registries.NARecipeSerializers;
import ru.netherdon.netheragriculture.registries.NARecipeTypes;

public class NetherCookingRecipe extends SmokingRecipe
{
    public NetherCookingRecipe(ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience, int cookingTime)
    {
        super(id, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeType<?> getType()
    {
        return NARecipeTypes.NETHER_COOKING.value();
    }

    @Override
    public ItemStack getToastSymbol()
    {
        return NAItems.BLACK_FURNACE.value().getDefaultInstance();
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return NARecipeSerializers.NETHER_COOKING.value();
    }
    public static class Serializer implements RecipeSerializer<NetherCookingRecipe>
    {
        private NetherCookingRecipe fromSmoking(SmokingRecipe recipe)
        {
            return new NetherCookingRecipe(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getIngredients().get(0),
                recipe.getResultItem(RegistryAccess.EMPTY), recipe.getExperience(), recipe.getCookingTime());
        }

        @Override
        public NetherCookingRecipe fromJson(ResourceLocation id, JsonObject json)
        {
            return fromSmoking(RecipeSerializer.SMOKING_RECIPE.fromJson(id, json));
        }

        @Override
        public NetherCookingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer)
        {
            return fromSmoking(RecipeSerializer.SMOKING_RECIPE.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, NetherCookingRecipe recipe)
        {
            RecipeSerializer.SMOKING_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
