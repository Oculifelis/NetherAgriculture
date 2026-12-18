package ru.netherdon.netheragriculture.compat.clothconfig;

import com.google.common.collect.Lists;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.common.ForgeConfigSpec;

import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.NAServerConfig;

import java.util.List;
import java.util.Optional;

import static ru.netherdon.netheragriculture.misc.TranslationHelper.text;

public final class ConfigScreenHelper
{
    private static final Component INWORLD_CATEGORY_DESCRIPTION = text("config","inworld_category_description").withStyle(ChatFormatting.RED);
    private static final Component ONLINE_MODE_CATEGORY_DESCRIPTION = text("config","online_mode_category_description").withStyle(ChatFormatting.RED);
    private static final Component CHANGE_ALERT = text("config", "server_properties_change_alert").withStyle(ChatFormatting.YELLOW);

    public static <T extends Enum<T>> EnumSelectorBuilder<T> enumSelector(ForgeConfigSpec.EnumValue<T> configValue, ConfigEntryBuilder builder, Class<T> enumClass, ConfigPermission permission)
    {
        return init(
            builder.startEnumSelector(name(configValue), enumClass, value(configValue, permission))
                .setEnumNameProvider((val) -> Component.literal(
                    val instanceof StringRepresentable str
                        ? str.getSerializedName()
                        : val.name()
                )),
            configValue, permission
        );
    }

    public static BooleanToggleBuilder booleanToggle(ForgeConfigSpec.BooleanValue configValue, ConfigEntryBuilder builder, ConfigPermission permission)
    {
        return init(
            builder.startBooleanToggle(name(configValue), value(configValue, permission)),
            configValue, permission
        );
    }

    public static IntFieldBuilder intField(ForgeConfigSpec.ConfigValue<Integer> configValue, ConfigEntryBuilder builder, ConfigPermission permission)
    {
        var result = init(
            builder.startIntField(name(configValue), value(configValue, permission)),
            configValue, permission
        );

        ForgeConfigSpec.Range<Integer> range = spec(configValue).getRange();
        if (range != null)
        {
            result.setMin(range.getMin());
            result.setMax(range.getMax());
        }

        return result;
    }

    public static IntSliderBuilder percentageSlider(ForgeConfigSpec.ConfigValue<Integer> configValue, ConfigEntryBuilder builder, ConfigPermission permission)
    {
        ForgeConfigSpec.Range<Integer> range = spec(configValue).getRange();
        return init(
            builder.startIntSlider(name(configValue), value(configValue, permission), range.getMin(), range.getMax()),
            configValue, permission
        ).setTextGetter((value) -> Component.literal(value + "%"));
    }

    public static <V, T extends AbstractFieldBuilder<V, ?, ?>> T init(T t, ForgeConfigSpec.ConfigValue<V> configValue, ConfigPermission permission)
    {
        t.setDefaultValue(configValue.getDefault());
        t.setSaveConsumer(permission.entryAvailable() ? (value) ->
        {
            configValue.set(value);
            configValue.save();
        } : null);
        t.setRequirement(permission::entryAvailable);
        t.setTooltip(tooltip(configValue, permission));
        t.requireRestart(spec(configValue).needsWorldRestart());
        return t;
    }

    public static <T> T value(ForgeConfigSpec.ConfigValue<T> configValue, ConfigPermission permission)
    {
        return permission.levelLoaded() ? configValue.get() : configValue.getDefault();
    }

    private static ForgeConfigSpec.ValueSpec spec(ForgeConfigSpec.ConfigValue<?> value)
    {
        List<String> path = value.getPath();
        ForgeConfigSpec common = NACommonConfig.getSpec();
        ForgeConfigSpec owner = common.getValues().get(path) == value ? common : NAServerConfig.getSpec();
        return owner.getSpec().get(path);
    }

    public static Component name(ForgeConfigSpec.ConfigValue<?> value)
    {
        String key = spec(value).getTranslationKey();
        if (key == null)
        {
            key = String.join(".", value.getPath());
        }
        return Component.translatable(key);
    }

    public static Optional<Component[]> tooltip(ForgeConfigSpec.ConfigValue<?> value, ConfigPermission permission)
    {
        List<Component> list = Lists.newArrayList();
        String key = spec(value).getTranslationKey();
        if (key == null)
        {
            return Optional.empty();
        }

        Component text = Component.translatableWithFallback(key + ".tooltip", "");
        if (!text.getString().isEmpty())
        {
            list.add(text);
        }

        if (!permission.levelLoaded())
        {
            list.add(INWORLD_CATEGORY_DESCRIPTION);
        }
        else if (!permission.isSingleplayer())
        {
            list.add(ONLINE_MODE_CATEGORY_DESCRIPTION);
        }

        if (list.isEmpty())
        {
            return Optional.empty();
        }

        return Optional.of(list.toArray(new Component[0]));
    }
}
