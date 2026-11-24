package ru.netherdon.netheragriculture.services;

import ru.netherdon.netheragriculture.services.forge.RecipeServiceImpl;
import net.minecraft.world.inventory.RecipeBookType;
import org.jetbrains.annotations.Contract;

public final class RecipeService
{
    @Contract(pure = true)
    public static RecipeBookType getBlackFurnaceRecipeBookType()
    {
        return RecipeServiceImpl.getBlackFurnaceRecipeBookType();
    }
}
