package ru.netherdon.netheragriculture.recipes.crafting;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import ru.netherdon.netheragriculture.registries.NARecipeSerializers;

public class EmptyingStorageRecipe implements CraftingRecipe
{
    private final ResourceLocation id;
    private final Ingredient input;
    private final ItemStack storage;
    private final ItemStack result;

    public EmptyingStorageRecipe(ResourceLocation id, Ingredient input, ItemStack storage, ItemStack result)
    {
        this.id = id;
        this.input = input;
        this.storage = storage;
        this.result = result;
    }

    @Override
    public ResourceLocation getId()
    {
        return this.id;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level)
    {
        int inputCount = 0;
        for (int i = 0; i < input.getContainerSize(); i++)
        {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
            {
                continue;
            }

            if (this.input.test(stack))
            {
                inputCount++;
                continue;
            }

            return false;
        }

        return inputCount == 1;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries)
    {
        return this.result.copy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries)
    {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return NonNullList.of(Ingredient.EMPTY, this.input);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input)
    {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < input.getContainerSize(); i++)
        {
            ItemStack stack = input.getItem(i);
            if (this.input.test(stack))
            {
                ItemStack remainingStack = this.storage.copy();
                remaining.set(i, remainingStack);
            }
        }

        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= 1 && height >= 1;
    }

    @Override
    public CraftingBookCategory category()
    {
        return CraftingBookCategory.MISC;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return NARecipeSerializers.EMPTYING_STORAGE.value();
    }

    public static class Serializer implements RecipeSerializer<EmptyingStorageRecipe>
    {
        @Override
        public EmptyingStorageRecipe fromJson(ResourceLocation id, JsonObject json)
        {
            Ingredient input = Ingredient.fromJson(json.get("input"), false);
            ItemStack storage = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "storage"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new EmptyingStorageRecipe(id, input, storage, result);
        }

        @Override
        public EmptyingStorageRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer)
        {
            return new EmptyingStorageRecipe(id, Ingredient.fromNetwork(buffer), buffer.readItem(), buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, EmptyingStorageRecipe recipe)
        {
            recipe.input.toNetwork(buffer);
            buffer.writeItem(recipe.storage);
            buffer.writeItem(recipe.result);
        }
    }
}
