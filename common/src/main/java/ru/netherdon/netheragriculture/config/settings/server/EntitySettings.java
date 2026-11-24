package ru.netherdon.netheragriculture.config.settings.server;

import net.minecraftforge.common.ForgeConfigSpec;
import ru.netherdon.netheragriculture.misc.TranslationBuilder;

public record EntitySettings(
    ForgeConfigSpec.BooleanValue burningFromItemEnabled,
    ForgeConfigSpec.BooleanValue burningFromBlazeFlightEnabled
)
{
    public static final boolean DEFAULT_BURNING_FROM_ITEMS_ENABLED = true;
    public static final boolean DEFAULT_BURNING_FROM_BLAZE_FLIGHT_ENABLED = true;

    public boolean isBurningFromItemEnabled() { return this.burningFromItemEnabled.get(); }
    public boolean isBurningFromBlazeFlightEnabled() { return this.burningFromBlazeFlightEnabled.get(); }

    public static EntitySettings create(ForgeConfigSpec.Builder builder, TranslationBuilder translation)
    {
        builder.push("Entity");
        translation.push("entity");
        var settings = new EntitySettings(
            builder.worldRestart()
                .translation(translation.build("burning_from_items"))
                .define("burningFromItemsEnabled", DEFAULT_BURNING_FROM_ITEMS_ENABLED),
            builder.worldRestart()
                .translation(translation.build("burning_from_blaze_flight"))
                .define("burningFromBlazeFlightEnabled", DEFAULT_BURNING_FROM_BLAZE_FLIGHT_ENABLED)
        );
        translation.pop();
        builder.pop();
        return settings;
    }
}
