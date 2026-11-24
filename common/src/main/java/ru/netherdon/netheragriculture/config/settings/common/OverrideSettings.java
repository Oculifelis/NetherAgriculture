package ru.netherdon.netheragriculture.config.settings.common;

import net.minecraftforge.common.ForgeConfigSpec;
import ru.netherdon.netheragriculture.misc.TranslationBuilder;

public record OverrideSettings(
    LootModifierSettings lootModifier,
    ConfiguredFeatureSettings configuredFeature
)
{
    public static OverrideSettings create(ForgeConfigSpec.Builder builder, TranslationBuilder translation)
    {
        builder.push("Overrides");
        translation.push("overrides");
        var settings = new OverrideSettings(
            LootModifierSettings.create(builder, translation),
            ConfiguredFeatureSettings.create(builder, translation)
        );
        translation.pop();
        builder.pop();
        return settings;
    }
}
