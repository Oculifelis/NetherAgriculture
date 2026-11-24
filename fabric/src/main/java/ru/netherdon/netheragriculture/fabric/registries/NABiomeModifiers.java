package ru.netherdon.netheragriculture.fabric.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import java.util.Comparator;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.registries.NAFeatureKeys;

public final class NABiomeModifiers
{
    private record Placement(HolderSet<Biome> biomes, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        static final Codec<Placement> CODEC = RecordCodecBuilder.create(i -> i.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(Placement::biomes),
                GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(Placement::step),
                ResourceKey.codec(Registries.PLACED_FEATURE).fieldOf("feature").forGetter(Placement::feature)
        ).apply(i, Placement::new));
    }

    private static final ResourceKey<Registry<Placement>> KEY = ResourceKey.createRegistryKey(NetherAgriculture.location("biome_vegetation"));

    public static void initialize()
    {
        DynamicRegistries.register(KEY, Placement.CODEC);
        Map<Biome, Registry<Placement>> tables = Collections.synchronizedMap(new WeakHashMap<>());
        DynamicRegistrySetupCallback.EVENT.register(view -> view.getOptional(KEY).ifPresent(table ->
                view.registerEntryAdded(Registries.BIOME, (id, name, biome) -> tables.put(biome, table))));
        Function<BiomeSelectionContext, Registry<Placement>> lookup = biome -> tables.get(biome.getBiomeHolder().value());

        // Fabric sorts additions by their modification id, including additions from other mods.
        var defaults = NAFeatureKeys.placedKeys();
        for (var key : defaults) {
            BiomeModifications.create(key.identifier()).add(ModificationPhase.ADDITIONS, biome -> lookup.apply(biome) != null,
                    (biome, changes) -> lookup.apply(biome).get(key.identifier()).ifPresent(entry -> {
                        var rule = entry.value();
                        if (rule.biomes.contains(biome.getBiomeHolder()))
                            changes.getGenerationSettings().addFeature(rule.step, rule.feature);
                    }));
        }
        BiomeModifications.create(NetherAgriculture.location("extra_vegetation")).add(ModificationPhase.ADDITIONS,
                biome -> lookup.apply(biome) != null, (biome, changes) -> lookup.apply(biome).entrySet().stream()
                        .filter(entry -> !defaults.contains(ResourceKey.create(Registries.PLACED_FEATURE, entry.getKey().identifier())))
                        .sorted(Comparator.comparing(entry -> entry.getKey().identifier()))
                        .map(java.util.Map.Entry::getValue).filter(rule -> rule.biomes.contains(biome.getBiomeHolder()))
                        .forEach(rule -> changes.getGenerationSettings().addFeature(rule.step, rule.feature)));
    }
}
