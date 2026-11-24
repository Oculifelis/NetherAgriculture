package ru.netherdon.netheragriculture.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import ru.netherdon.netheragriculture.blocks.entities.containers.BlackFurnaceMenu;
import ru.netherdon.netheragriculture.recipes.furnace.NetherCookingRecipe;
import java.util.ArrayList;
import java.util.List;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.registries.NAItems;
import ru.netherdon.netheragriculture.registries.NAMenuTypes;
import ru.netherdon.netheragriculture.registries.NARecipeTypes;

@EmiEntrypoint
public class NAEmiPlugin implements EmiPlugin
{
    private static final EmiRecipeCategory NETHER_COOKING = new EmiRecipeCategory(
        NetherAgriculture.location("nether_cooking"),
        EmiStack.of(NAItems.BLACK_FURNACE.value())
    );

    @Override
    public void register(EmiRegistry registry)
    {
        registry.addCategory(NETHER_COOKING);

        registry.addWorkstation(NETHER_COOKING, EmiStack.of(NAItems.BLACK_FURNACE.value()));

        registry.addRecipeHandler(NAMenuTypes.BLACK_FURNACE.value(), new BlackFurnaceHandler());

        for (var recipe : registry.getRecipeManager().getAllRecipesFor(NARecipeTypes.NETHER_COOKING.value()))
        {
            registry.addRecipe(new BlackFurnaceRecipe(recipe));
        }
    }

    private static final class BlackFurnaceRecipe extends BasicEmiRecipe
    {
        private final NetherCookingRecipe recipe;

        BlackFurnaceRecipe(NetherCookingRecipe recipe)
        {
            super(NETHER_COOKING, recipe.getId(), 96, 51);
            this.recipe = recipe;
            inputs.add(EmiIngredient.of(recipe.getIngredients().get(0)));
            outputs.add(EmiStack.of(recipe.getResultItem(RegistryAccess.EMPTY)));
        }

        @Override
        public void addWidgets(WidgetHolder widgets)
        {
            widgets.addSlot(inputs.get(0), 1, 2);
            widgets.addTexture(EmiTexture.EMPTY_FLAME, 3, 22);
            widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 3, 22, 4000, false, true, true);
            widgets.addFillingArrow(29, 10, Math.max(1, recipe.getCookingTime()) * 50);
            widgets.addSlot(outputs.get(0), 70, 9).recipeContext(this);
            widgets.addText(Component.translatable("netheragriculture.viewer.cooking_time", recipe.getCookingTime() / 20F), 24, 31, 0xFF808080, false);
            if (recipe.getExperience() > 0F)
                widgets.addText(Component.translatable("netheragriculture.viewer.experience", recipe.getExperience()), 24, 41, 0xFF808080, false);
        }
    }

    private static final class BlackFurnaceHandler implements StandardRecipeHandler<BlackFurnaceMenu>
    {
        @Override
        public boolean supportsRecipe(EmiRecipe recipe) { return recipe.getCategory() == NETHER_COOKING; }

        @Override
        public List<Slot> getInputSources(BlackFurnaceMenu menu)
        {
            List<Slot> sources = new ArrayList<>(menu.slots.subList(3, menu.slots.size()));
            sources.add(menu.getSlot(0));
            return sources;
        }

        @Override
        public List<Slot> getCraftingSlots(BlackFurnaceMenu menu) { return List.of(menu.getSlot(0)); }

        @Override
        public Slot getOutputSlot(BlackFurnaceMenu menu) { return menu.getSlot(2); }
    }
}
