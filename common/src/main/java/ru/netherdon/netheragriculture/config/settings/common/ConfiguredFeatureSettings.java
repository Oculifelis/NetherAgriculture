package ru.netherdon.netheragriculture.config.settings.common;

import net.minecraftforge.common.ForgeConfigSpec;
import ru.netherdon.netheragriculture.misc.TranslationBuilder;

public record ConfiguredFeatureSettings(
    ForgeConfigSpec.BooleanValue crimsonForestVegetationEnabled,
    ForgeConfigSpec.BooleanValue crimsonNyliumBonemealEnabled,
    ForgeConfigSpec.BooleanValue warpedForestVegetationEnabled,
    ForgeConfigSpec.BooleanValue warpedNyliumBonemealEnabled
)
{
    public boolean isCrimsonForestVegetationEnabled()
    {
        return this.crimsonForestVegetationEnabled.get();
    }

    public boolean isCrimsonNyliumBonemealEnabled()
    {
        return this.crimsonNyliumBonemealEnabled.get();
    }

    public boolean isWarpedForestVegetationEnabled()
    {
        return this.warpedForestVegetationEnabled.get();
    }

    public boolean isWarpedNyliumBonemealEnabled()
    {
        return this.warpedNyliumBonemealEnabled.get();
    }

    public static ConfiguredFeatureSettings create(ForgeConfigSpec.Builder builder, TranslationBuilder translation)
    {
        builder.push("ConfiguredFeatureModifiers");
        translation.push("configured_feature");
        var settings = new ConfiguredFeatureSettings(
            builder.worldRestart()
                .translation(translation.build("crimson_forest_vegetation"))
                .define("crimsonForestVegetationEnabled", true),
            builder.worldRestart()
                .translation(translation.build("crimson_nylium_bonemeal"))
                .define("crimsonNyliumBonemealEnabled", true),
            builder.worldRestart()
                .translation(translation.build("warped_forest_vegetation"))
                .define("warpedForestVegetationEnabled", true),
            builder.worldRestart()
                .translation(translation.build("warped_nylium_bonemeal"))
                .define("warpedNyliumBonemealEnabled", true)
        );
        translation.pop();
        builder.pop();
        return settings;
    }
}
