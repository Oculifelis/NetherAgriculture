package ru.netherdon.netheragriculture.services;

import ru.netherdon.netheragriculture.services.forge.ItemServiceImpl;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import org.jetbrains.annotations.Contract;

import java.util.function.Supplier;

public final class ItemService
{
    @Contract(pure = true)
    public static FoodProperties.Builder withEffect(FoodProperties.Builder builder, Supplier<MobEffectInstance> effect, float probability)
    {
        return ItemServiceImpl.withEffect(builder, effect, probability);
    }

    public static FoodProperties.Builder withEffects(FoodProperties.Builder builder, Supplier<MobEffectInstance>... effects)
    {
        for (var effect : effects)
        {
            builder = withEffect(builder, effect, 1f);
        }

        return builder;
    }
}
