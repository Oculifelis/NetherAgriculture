package ru.netherdon.netheragriculture.services.forge;

import net.minecraft.world.inventory.RecipeBookType;
import ru.netherdon.netheragriculture.forge.registries.NARecipeBookTypes;

public final class RecipeServiceImpl
{
    public static RecipeBookType getBlackFurnaceRecipeBookType()
    {
        return NARecipeBookTypes.blackFurnace();
    }
}
