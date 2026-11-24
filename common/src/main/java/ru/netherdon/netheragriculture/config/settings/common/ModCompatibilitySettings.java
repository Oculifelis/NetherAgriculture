package ru.netherdon.netheragriculture.config.settings.common;

import net.minecraftforge.common.ForgeConfigSpec;
import ru.netherdon.netheragriculture.misc.TranslationBuilder;

public record ModCompatibilitySettings(
    FarmersDelightSettings farmersDelight,
    NethersDelightSettings nethersDelight
)
{
    public static ModCompatibilitySettings create(ForgeConfigSpec.Builder builder, TranslationBuilder translation)
    {
        builder.push("ModCompatibility");
        translation.push("mod_compatibility");
        var settings = new ModCompatibilitySettings(
            FarmersDelightSettings.create(builder, translation),
            NethersDelightSettings.create(builder, translation)
        );
        translation.pop();
        builder.pop();
        return settings;
    }
}
