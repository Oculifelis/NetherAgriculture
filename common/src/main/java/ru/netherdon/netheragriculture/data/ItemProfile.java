package ru.netherdon.netheragriculture.data;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.items.properties.NAFood;

public record ItemProfile(Optional<Meal> food, Optional<Integer> burningTicks, Optional<Identifier> container,
                          Optional<List<Effect>> striderEffects, Optional<Identifier> compostProvider,
                          Optional<Identifier> fuelProvider) {
    public static final ResourceKey<Registry<ItemProfile>> REGISTRY = ResourceKey.createRegistryKey(NetherAgriculture.location("item_profile"));
    public static final Codec<ItemProfile> CODEC = RecordCodecBuilder.create(i -> i.group(
            Meal.CODEC.optionalFieldOf("food").forGetter(ItemProfile::food),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("burning_ticks").forGetter(ItemProfile::burningTicks),
            Identifier.CODEC.optionalFieldOf("container").forGetter(ItemProfile::container),
            Effect.CODEC.listOf().optionalFieldOf("strider_effects").forGetter(ItemProfile::striderEffects),
            Identifier.CODEC.optionalFieldOf("compost_provider").forGetter(ItemProfile::compostProvider),
            Identifier.CODEC.optionalFieldOf("fuel_provider").forGetter(ItemProfile::fuelProvider)
    ).apply(i, ItemProfile::new));
    private static final Map<String, ItemProfile> bundled = new ConcurrentHashMap<>();

    public record Effect(Identifier id, int ticks, int amplifier, float chance) {
        static final Codec<Effect> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("id").forGetter(Effect::id),
                Codec.intRange(-1, Integer.MAX_VALUE).fieldOf("ticks").forGetter(Effect::ticks),
                Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier),
                Codec.floatRange(0, 1).optionalFieldOf("chance", 1f).forGetter(Effect::chance)
        ).apply(i, Effect::new));

        public MobEffectInstance create() {
            return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getOrThrow(ResourceKey.create(Registries.MOB_EFFECT, id)), ticks, amplifier);
        }
    }

    public record Meal(int nutrition, float saturationModifier, boolean alwaysEdible, int consumeTicks,
                       Optional<Identifier> drinkSound, Optional<Identifier> remainder, List<Effect> effects) {
        static final Codec<Meal> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, Integer.MAX_VALUE).fieldOf("nutrition").forGetter(Meal::nutrition),
                Codec.floatRange(0, Float.MAX_VALUE).fieldOf("saturation_modifier").forGetter(Meal::saturationModifier),
                Codec.BOOL.optionalFieldOf("always_edible", false).forGetter(Meal::alwaysEdible),
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("consume_ticks", 32).forGetter(Meal::consumeTicks),
                Identifier.CODEC.optionalFieldOf("drink_sound").forGetter(Meal::drinkSound),
                Identifier.CODEC.optionalFieldOf("remainder").forGetter(Meal::remainder),
                Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(Meal::effects)
        ).apply(i, Meal::new));

        public NAFood create() {
            var builder = NAFood.builder().nutrition(nutrition).saturationModifier(saturationModifier).consumeTicks(consumeTicks);
            if (alwaysEdible) builder.alwaysEdible();
            drinkSound.ifPresent(id -> builder.drink(BuiltInRegistries.SOUND_EVENT.getOrThrow(ResourceKey.create(Registries.SOUND_EVENT, id)), consumeTicks));
            remainder.ifPresent(id -> builder.usingConvertsTo(item(id)));
            for (Effect effect : effects) builder.effect(effect::create, effect.chance());
            return builder.build();
        }
    }

    public static Item item(Identifier id) {
        return BuiltInRegistries.ITEM.getValueOrThrow(ResourceKey.create(Registries.ITEM, id));
    }

    public static Optional<ItemProfile> find(HolderLookup.Provider registries, Item item) {
        if (registries == null) return Optional.empty();
        var key = ResourceKey.create(REGISTRY, BuiltInRegistries.ITEM.getKey(item));
        return registries.lookup(REGISTRY).flatMap(table -> table.get(key)).map(holder -> holder.value());
    }

    public static void apply(DataComponentMap.Builder components, HolderLookup.Provider registries, Item item) {
        find(registries, item).ifPresent(profile -> {
            profile.food.ifPresent(meal -> {
                var food = meal.create();
                components.set(DataComponents.FOOD, food.food());
                components.set(DataComponents.CONSUMABLE, food.consumable());
                components.set(DataComponents.USE_REMAINDER, meal.remainder().map(id -> new UseRemainder(new ItemStackTemplate(item(id)))).orElse(null));
            });
            profile.compostProvider.ifPresent(id -> components.set(DataComponents.COMPOSTABLE,
                    new Compostable(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, id))));
            profile.fuelProvider.ifPresent(id -> components.set(DataComponents.COOKING_FUEL,
                    new CookingFuel(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, id), ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)));
        });
    }

    /** Startup values for callers that have no world registry. */
    public static Optional<ItemProfile> bundledIfPresent(String path) {
        String file = "/data/netheragriculture/netheragriculture/item_profile/" + path + ".json";
        return ItemProfile.class.getResource(file) == null ? Optional.empty() : Optional.of(bundled(path));
    }

    public static ItemProfile bundled(String path) {
        return bundled.computeIfAbsent(path, name -> {
            String file = "/data/netheragriculture/netheragriculture/item_profile/" + name + ".json";
            try (var stream = ItemProfile.class.getResourceAsStream(file)) {
                if (stream == null) throw new IllegalStateException("Missing " + file);
                try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
                }
            } catch (IOException e) {
                throw new IllegalStateException(file, e);
            }
        });
    }
}
