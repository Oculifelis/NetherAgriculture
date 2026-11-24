package ru.netherdon.netheragriculture.registries;

import ru.netherdon.netheragriculture.data.ItemProfile;
import ru.netherdon.netheragriculture.items.properties.NAFood;

/** Shipped food values for registration-time integrations. World item stacks use pack profiles. */
public final class NAFoods {
    public static final NAFood CRIMSON_BERRY = meal("crimson_berry");
    public static final NAFood WARPED_BERRY = meal("warped_berry");
    public static final NAFood LOTHUN = meal("lothun");
    public static final NAFood SINFUL_EYES = meal("sinful_eyes");
    public static final NAFood MORTOFRUCT = meal("mortofruct_half");
    public static final NAFood AZURE_MELON_SLICE = meal("azure_melon_slice");
    public static final NAFood BLAZE_FRUIT = meal("blaze_fruit");
    public static final NAFood HOGLIN_MEAT = meal("hoglin_meat");
    public static final NAFood COOKED_HOGLIN_MEAT = meal("cooked_hoglin_meat");
    public static final NAFood STRIDER_LEG = meal("strider_leg");
    public static final NAFood COOKED_STRIDER_LEG = meal("cooked_strider_leg");
    public static final NAFood BLAZE_CREAM_SOUP = meal("blaze_cream_soup");
    public static final NAFood GLAZED_HOGLIN_MEAT = meal("glazed_hoglin_meat");
    public static final NAFood AZURE_MELON_PUREE = meal("azure_melon_puree");
    public static final NAFood NETHER_MUSHROOM_STEW = meal("nether_mushroom_stew");
    public static final NAFood GLOWING_MUSHROOM_STEW = meal("glowing_mushroom_stew");
    public static final NAFood NETHER_FRUIT_SALAD = meal("nether_fruit_salad");
    public static final NAFood AZURE_MELON_JELLY = meal("azure_melon_jelly");
    public static final NAFood NETHER_BERRY_JELLY = meal("nether_berry_jelly");
    public static final NAFood CRIMSON_BERRY_JAM = meal("crimson_berry_jam");
    public static final NAFood WARPED_BERRY_JAM = meal("warped_berry_jam");
    public static final NAFood NETHER_PORK_ROAST = meal("nether_pork_roast");
    public static final NAFood STRIDER_WITH_VEGETABLES = meal("strider_with_vegetables");
    public static final NAFood NETHER_BARBECUE_ON_A_STICK = meal("nether_barbecue_on_a_stick");
    public static final NAFood BLAZING_BLEND = meal("blazing_blend");
    public static final NAFood BLAZING_GOLDEN_LOTHUN = meal("blazing_golden_lothun");

    private static NAFood meal(String path) {
        return ItemProfile.bundled(path).food().orElseThrow().create();
    }

    private NAFoods() {}
}
