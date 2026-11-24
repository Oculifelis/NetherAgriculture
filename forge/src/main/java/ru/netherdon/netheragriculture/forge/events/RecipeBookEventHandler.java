package ru.netherdon.netheragriculture.forge.events;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterRecipeBookCategoriesEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.forge.registries.NARecipeBookCategories;
import ru.netherdon.netheragriculture.forge.registries.NARecipeBookTypes;
import ru.netherdon.netheragriculture.recipes.furnace.NetherCookingRecipe;
import ru.netherdon.netheragriculture.registries.NARecipeTypes;

import java.util.List;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = NetherAgriculture.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RecipeBookEventHandler
{
    @SubscribeEvent
    public static void initCategories(RegisterRecipeBookCategoriesEvent event)
    {
        event.registerRecipeCategoryFinder(NARecipeTypes.NETHER_COOKING.value(), (recipe) ->
            ((NetherCookingRecipe)recipe).category() == CookingBookCategory.FOOD
                ? NARecipeBookCategories.blackFurnaceFood()
                : NARecipeBookCategories.blackFurnaceMisc()
        );

        event.registerBookCategories(NARecipeBookTypes.blackFurnace(), ImmutableList.of(
            NARecipeBookCategories.blackFurnaceSearch(),
            NARecipeBookCategories.blackFurnaceFood(),
            NARecipeBookCategories.blackFurnaceMisc()
        ));

        event.registerAggregateCategory(
            NARecipeBookCategories.blackFurnaceSearch(), List.of(
                NARecipeBookCategories.blackFurnaceFood(),
                NARecipeBookCategories.blackFurnaceMisc()
            )
        );
    }
}
