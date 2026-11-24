package ru.netherdon.netheragriculture.forge.registries;

import net.minecraft.world.inventory.RecipeBookType;

public final class NARecipeBookTypes
{
    public static final RecipeBookType BLACK_FURNACE = RecipeBookType.create("NETHERAGRICULTURE_BLACK_FURNACE");

    public static RecipeBookType blackFurnace()
    {
        return BLACK_FURNACE;
    }
}
