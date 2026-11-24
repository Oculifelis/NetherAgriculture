package ru.netherdon.netheragriculture.registries;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import ru.netherdon.netheragriculture.NetherAgriculture;

public record NAPiglinBartering(List<Entry> entries) {
    public static final ResourceKey<Registry<NAPiglinBartering>> REGISTRY = ResourceKey.createRegistryKey(NetherAgriculture.location("barter"));
    private static final ResourceKey<NAPiglinBartering> PIGLIN = ResourceKey.create(REGISTRY, NetherAgriculture.location("piglin"));
    public static final Codec<NAPiglinBartering> CODEC = Entry.CODEC.listOf().fieldOf("entries")
            .xmap(NAPiglinBartering::new, NAPiglinBartering::entries).codec();

    public record Entry(Identifier item, int min, int max, int weight) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.<Entry>create(i -> i.group(
                Identifier.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("min").forGetter(Entry::min),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("max").forGetter(Entry::max),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight").forGetter(Entry::weight)
        ).apply(i, Entry::new)).validate(e -> e.max >= e.min ? DataResult.success(e) : DataResult.error(() -> "max must be at least min"));

        LootPoolEntryContainer lootEntry() {
            var result = BuiltInRegistries.ITEM.getValueOrThrow(ResourceKey.create(Registries.ITEM, item));
            return LootItem.lootTableItem(result).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)))
                    .setWeight(weight).build();
        }
    }

    public NAPiglinBartering() { this(List.of()); }

    public static List<LootPoolEntryContainer> getAdditionalEntries(HolderGetter.Provider registries) {
        return registries.lookup(REGISTRY).flatMap(table -> table.get(PIGLIN))
                .map(entry -> entry.value().entries.stream().map(Entry::lootEntry).toList()).orElse(List.of());
    }

    /** Registration-time callers receive the bundled table. */
    public static List<LootPoolEntryContainer> getAdditionalEntries() {
        String file = "/data/netheragriculture/netheragriculture/barter/piglin.json";
        try (var stream = NAPiglinBartering.class.getResourceAsStream(file)) {
            if (stream == null) throw new IllegalStateException("Missing " + file);
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                var table = CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
                return table.entries.stream().map(Entry::lootEntry).toList();
            }
        } catch (IOException e) {
            throw new IllegalStateException(file, e);
        }
    }
}
