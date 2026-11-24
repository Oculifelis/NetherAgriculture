package ru.netherdon.netheragriculture.registries;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;

import static ru.netherdon.netheragriculture.services.ItemService.withEffect;
import static ru.netherdon.netheragriculture.services.ItemService.withEffects;

public final class NAFoods
{
    public static final FoodProperties CRIMSON_BERRY = new FoodProperties.Builder()
        .nutrition(2).saturationMod(0.2f).fast()
        .build();

    public static final FoodProperties WARPED_BERRY = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(NAMobEffects.WARP.value(), 400), 0.15f
        )
        .nutrition(3).saturationMod(0.2f).fast()
        .build();

    public static final FoodProperties LOTHUN = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.CONFUSION, 300), 0.2f
        )
        .nutrition(4).saturationMod(0.7F)
        .build();

    public static final FoodProperties SINFUL_EYES = new FoodProperties.Builder()
        .nutrition(2).saturationMod(0.4F)
        .build();

    public static final FoodProperties MORTOFRUCT = new FoodProperties.Builder()
        .nutrition(3).saturationMod(0.5f).build();

    public static final FoodProperties AZURE_MELON_SLICE = new FoodProperties.Builder()
        .nutrition(3).saturationMod(0.2f).build();

    public static final FoodProperties BLAZE_FRUIT = new FoodProperties.Builder()
        .nutrition(1).saturationMod(0.05f).build();

    public static final FoodProperties HOGLIN_MEAT = new FoodProperties.Builder()
        .nutrition(4).saturationMod(0.3f).build();

    public static final FoodProperties COOKED_HOGLIN_MEAT = new FoodProperties.Builder()
        .nutrition(9).saturationMod(0.7f).build();

    public static final FoodProperties STRIDER_LEG = new FoodProperties.Builder()
        .nutrition(2).saturationMod(0.2f).build();

    public static final FoodProperties COOKED_STRIDER_LEG = new FoodProperties.Builder()
        .nutrition(7).saturationMod(0.6f).build();

    public static final FoodProperties BLAZE_CREAM_SOUP = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(NAMobEffects.BLAZE_FLIGHT.value(), 200), 1f
        )
        .nutrition(11).saturationMod(0.7f).alwaysEat()
        .build();

    public static final FoodProperties GLAZED_HOGLIN_MEAT = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300), 0.9f
        )
        .nutrition(12).saturationMod(1.05f).alwaysEat()
        .build();

    public static final FoodProperties AZURE_MELON_PUREE = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.LUCK, 200), 1f
        )
        .nutrition(9).saturationMod(0.35f).alwaysEat()
        .build();

    public static final FoodProperties NETHER_MUSHROOM_STEW = new FoodProperties.Builder()
        .nutrition(6).saturationMod(0.6f).build();

    public static final FoodProperties GLOWING_MUSHROOM_STEW = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.GLOWING, 100), 1f
        )
        .nutrition(6).saturationMod(0.6f).build();

    public static final FoodProperties NETHER_FRUIT_SALAD = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.REGENERATION, 200), 1f
        )
        .nutrition(8).saturationMod(0.55f).alwaysEat()
        .build();

    public static final FoodProperties AZURE_MELON_JELLY = new FoodProperties.Builder()
        .nutrition(8).saturationMod(0.4f).alwaysEat()
        .build();

    public static final FoodProperties NETHER_BERRY_JELLY = new FoodProperties.Builder()
        .nutrition(8).saturationMod(0.3f).alwaysEat()
        .build();

    public static final FoodProperties CRIMSON_BERRY_JAM = new FoodProperties.Builder()
        .nutrition(5).saturationMod(0.5f).alwaysEat()
        .build();

    public static final FoodProperties WARPED_BERRY_JAM = new FoodProperties.Builder()
        .nutrition(8).saturationMod(0.10f).alwaysEat()
        .build();

    public static final FoodProperties NETHER_PORK_ROAST = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100), 0.7f
        )
        .nutrition(15).saturationMod(0.7f).alwaysEat()
        .build();

    public static final FoodProperties STRIDER_WITH_VEGETABLES = withEffect(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300), 0.85f
        )
        .nutrition(10).saturationMod(1f).alwaysEat()
        .build();

    public static final FoodProperties NETHER_BARBECUE_ON_A_STICK = new FoodProperties.Builder()
        .nutrition(9).saturationMod(0.9f)
        .build();

    public static final FoodProperties BLAZING_BLEND = new FoodProperties.Builder()
        .nutrition(2).saturationMod(0.2f).alwaysEat()
        .build();

    public static final FoodProperties BLAZING_GOLDEN_LOTHUN = withEffects(new FoodProperties.Builder(),
            () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600),
            () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300)
        )
        .nutrition(7).saturationMod(0.7f).alwaysEat()
        .build();
}
