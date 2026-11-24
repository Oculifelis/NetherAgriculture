package ru.netherdon.netheragriculture.data;

import ru.netherdon.netheragriculture.NetherAgriculture;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;

public record BrewingRule(Holder<Potion> input, List<Item> ingredients, Holder<Potion> result) {
    public static final ResourceKey<Registry<BrewingRule>> REGISTRY = ResourceKey.createRegistryKey(NetherAgriculture.location("brewing"));
    public static final Codec<BrewingRule> CODEC = RecordCodecBuilder.create(i -> i.group(
            BuiltInRegistries.POTION.holderByNameCodec().fieldOf("input").forGetter(BrewingRule::input),
            BuiltInRegistries.ITEM.byNameCodec().listOf().fieldOf("ingredients").forGetter(BrewingRule::ingredients),
            BuiltInRegistries.POTION.holderByNameCodec().fieldOf("result").forGetter(BrewingRule::result)
    ).apply(i, BrewingRule::new));

    private void addTo(PotionBrewing.Builder builder) {
        for (Item ingredient : ingredients) builder.addMix(input, ingredient, result);
    }

    public static void addBundled(PotionBrewing.Builder builder, String name) {
        String path = "/data/netheragriculture/netheragriculture/brewing/" + name + ".json";
        try (var stream = BrewingRule.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing " + path);
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
                CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseReader(reader)).getOrThrow().addTo(builder);
            }
        } catch (IOException e) {
            throw new IllegalStateException(path, e);
        }
    }

    public static List<BrewingRule> entries(RegistryAccess registries) {
        return registries.lookup(REGISTRY).map(table -> table.stream().toList()).orElse(List.of());
    }

    public static void addMixes(PotionBrewing.Builder builder, RegistryAccess registries) {
        for (BrewingRule rule : entries(registries)) {
            rule.addTo(builder);
        }
    }
}
