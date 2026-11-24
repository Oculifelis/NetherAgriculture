package ru.netherdon.netheragriculture.data;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.settings.common.ConfiguredFeatureSettings;

public record VegetationPatch(List<Rule> rules) {
    private static final VegetationPatch EMPTY = new VegetationPatch(List.of());
    private static final Codec<VegetationPatch> CODEC = Rule.CODEC.listOf().fieldOf("rules").codec()
            .xmap(VegetationPatch::new, VegetationPatch::rules);

    enum Gate implements StringRepresentable {
        ALWAYS("always", settings -> true),
        CRIMSON_BONEMEAL("crimson_bonemeal", ConfiguredFeatureSettings::isCrimsonNyliumBonemealEnabled),
        WARPED_BONEMEAL("warped_bonemeal", ConfiguredFeatureSettings::isWarpedNyliumBonemealEnabled),
        CRIMSON_FOREST("crimson_forest", ConfiguredFeatureSettings::isCrimsonForestVegetationEnabled),
        WARPED_FOREST("warped_forest", ConfiguredFeatureSettings::isWarpedForestVegetationEnabled);

        private final String name;
        private final Predicate<ConfiguredFeatureSettings> enabled;

        Gate(String name, Predicate<ConfiguredFeatureSettings> enabled) {
            this.name = name;
            this.enabled = enabled;
        }

        public String getSerializedName() { return name; }
    }

    record Addition(Block block, int weight) {
        static final Codec<Addition> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(Addition::block),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight").forGetter(Addition::weight)
        ).apply(i, Addition::new));
    }

    record Rule(Optional<Block> whenContains, Gate gate, List<Addition> add) {
        static final Codec<Rule> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("when_contains").forGetter(Rule::whenContains),
                StringRepresentable.fromEnum(Gate::values).optionalFieldOf("gate", Gate.ALWAYS).forGetter(Rule::gate),
                Addition.CODEC.listOf().fieldOf("add").forGetter(Rule::add)
        ).apply(i, Rule::new));
    }

    public WeightedList<BlockState> apply(WeightedList<BlockState> original) {
        for (var rule : rules) {
            if (rule.whenContains.isPresent() && original.unwrap().stream().noneMatch(
                    entry -> entry.value().is(rule.whenContains.get()))) continue;
            if (rule.add.isEmpty() || !rule.gate.enabled.test(NACommonConfig.get().overrides.configuredFeature())) return original;
            var entries = new ArrayList<>(original.unwrap());
            for (var addition : rule.add) entries.add(new Weighted<>(addition.block.defaultBlockState(), addition.weight));
            return WeightedList.of(entries);
        }
        return original;
    }

    public static VegetationPatch load(ResourceManager resources, Identifier feature) {
        var file = file(feature);
        var resource = resources.getResource(file);
        if (resource.isEmpty()) return EMPTY;
        try (var reader = resource.get().openAsReader()) {
            return parse(reader, file);
        } catch (IOException e) {
            throw new IllegalStateException("Reading " + file, e);
        }
    }

    public static VegetationPatch bundled(Identifier feature) {
        var file = file(feature);
        var path = "/data/" + file.getNamespace() + "/" + file.getPath();
        try (var stream = VegetationPatch.class.getResourceAsStream(path)) {
            if (stream == null) return EMPTY;
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return parse(reader, file);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Reading " + file, e);
        }
    }

    private static VegetationPatch parse(Reader reader, Identifier file) {
        return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                .getOrThrow(message -> new IllegalArgumentException(file + " " + message));
    }

    private static Identifier file(Identifier feature) {
        return Identifier.fromNamespaceAndPath(feature.getNamespace(), "netheragriculture/vegetation/" + feature.getPath() + ".json");
    }
}
