package ru.netherdon.netheragriculture.forge.registries;

import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.netherdon.netheragriculture.registries.NAItems;


@OnlyIn(Dist.CLIENT)
public final class NARecipeBookCategories
{
    public static final RecipeBookCategories BLACK_FURNACE_SEARCH = RecipeBookCategories.create(
        "NETHERAGRICULTURE_BLACK_FURNACE_SEARCH", Items.COMPASS.getDefaultInstance()
    );

    public static final RecipeBookCategories BLACK_FURNACE_FOOD = RecipeBookCategories.create(
        "NETHERAGRICULTURE_BLACK_FURNACE_FOOD", NAItems.HOGLIN_MEAT.value().getDefaultInstance()
    );

    public static final RecipeBookCategories BLACK_FURNACE_MISC = RecipeBookCategories.create(
        "NETHERAGRICULTURE_BLACK_FURNACE_MISC", Items.LAVA_BUCKET.getDefaultInstance()
    );

    public static RecipeBookCategories blackFurnaceSearch()
    {
        return BLACK_FURNACE_SEARCH;
    }

    public static RecipeBookCategories blackFurnaceFood()
    {
        return BLACK_FURNACE_FOOD;
    }

    public static RecipeBookCategories blackFurnaceMisc()
    {
        return BLACK_FURNACE_MISC;
    }

}
