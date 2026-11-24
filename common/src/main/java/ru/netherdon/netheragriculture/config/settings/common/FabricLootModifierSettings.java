package ru.netherdon.netheragriculture.config.settings.common;

import net.minecraftforge.common.ForgeConfigSpec;
import ru.netherdon.netheragriculture.misc.TranslationBuilder;

public record FabricLootModifierSettings(
    ForgeConfigSpec.BooleanValue striderEnabled,
    ForgeConfigSpec.BooleanValue hoglinEnabled,
    ForgeConfigSpec.BooleanValue bastionHoglinStableEnabled,
    ForgeConfigSpec.BooleanValue netherBridgeEnabled
)
{
    public static final boolean DEFAULT_LOOT_MODIFIER_STRIDER_LEG_ENABLED = true;
    public static final boolean DEFAULT_LOOT_MODIFIER_HOGLIN_MEAT_ENABLED = true;
    public static final boolean DEFAULT_LOOT_MODIFIER_NETHER_BRIDGE_ENABLED = true;
    public static final boolean DEFAULT_LOOT_MODIFIER_BASTION_HOGLIN_STABLE_ENABLED = true;

    public boolean isStriderEnabled() { return this.striderEnabled.get(); }
    public boolean isHoglinEnabled() { return this.hoglinEnabled.get(); }
    public boolean isBastionHoglinStableEnabled() { return this.bastionHoglinStableEnabled.get(); }
    public boolean isNetherBridgeEnabled() { return this.netherBridgeEnabled.get(); }

    public static FabricLootModifierSettings create(ForgeConfigSpec.Builder builder, TranslationBuilder translation)
    {
        return new FabricLootModifierSettings(
            builder.translation(translation.build("strider"))
                .define("striderEnabled", DEFAULT_LOOT_MODIFIER_STRIDER_LEG_ENABLED),

            builder.translation(translation.build("hoglin"))
                .define("hoglinEnabled", DEFAULT_LOOT_MODIFIER_HOGLIN_MEAT_ENABLED),

            builder.translation(translation.build("nether_bridge"))
                .define("netherBridgeEnabled", DEFAULT_LOOT_MODIFIER_NETHER_BRIDGE_ENABLED),

            builder.translation(translation.build("bastion_hoglin_stable"))
                .define("bastionHoglinStableEnabled", DEFAULT_LOOT_MODIFIER_BASTION_HOGLIN_STABLE_ENABLED)
        );
    }
}
