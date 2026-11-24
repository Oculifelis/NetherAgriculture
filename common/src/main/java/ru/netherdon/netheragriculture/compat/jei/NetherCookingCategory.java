package ru.netherdon.netheragriculture.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.recipes.furnace.NetherCookingRecipe;
import ru.netherdon.netheragriculture.registries.NAItems;

public final class NetherCookingCategory implements IRecipeCategory<NetherCookingRecipe>
{
    public static final RecipeType<NetherCookingRecipe> TYPE = RecipeType.create(
        NetherAgriculture.ID, "nether_cooking", NetherCookingRecipe.class);
    private final IDrawable icon;

    public NetherCookingCategory(IGuiHelper gui)
    {
        this.icon = gui.createDrawableItemLike(NAItems.BLACK_FURNACE.value());
    }

    @Override public RecipeType<NetherCookingRecipe> getRecipeType() { return TYPE; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public Component getTitle() { return Component.translatable("emi.category.netheragriculture.nether_cooking"); }
    @Override public int getWidth() { return 105; }
    @Override public int getHeight() { return 50; }
    @Override public ResourceLocation getRegistryName(NetherCookingRecipe recipe) { return recipe.getId(); }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, NetherCookingRecipe recipe, IFocusGroup focuses)
    {
        layout.addInputSlot(3, 3).setStandardSlotBackground().addIngredients(recipe.getIngredients().get(0));
        layout.addOutputSlot(74, 10).setOutputSlotBackground().addItemStack(recipe.getResultItem(RegistryAccess.EMPTY));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, NetherCookingRecipe recipe, IFocusGroup focuses)
    {
        extras.addAnimatedRecipeFlame(200).setPosition(4, 22);
        extras.addAnimatedRecipeArrow(Math.max(1, recipe.getCookingTime())).setPosition(27, 10);
        extras.addText(Component.translatable("netheragriculture.viewer.cooking_time", recipe.getCookingTime() / 20F), 80, 10)
            .setColor(0xFF808080).setPosition(23, 30);
        if (recipe.getExperience() > 0F)
            extras.addText(Component.translatable("netheragriculture.viewer.experience", recipe.getExperience()), 80, 10)
                .setColor(0xFF808080).setPosition(23, 40);
    }
}
