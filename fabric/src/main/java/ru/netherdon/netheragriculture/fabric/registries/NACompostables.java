package ru.netherdon.netheragriculture.fabric.registries;

import ru.netherdon.netheragriculture.NetherAgriculture;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ComposterBlock;

public final class NACompostables {
    private static final String PREFIX = "compost_chance/";
    private record Change(Float previous, Float applied) {}
    private static final Map<Item, Change> changes = new HashMap<>();

    public static void initialize() {
        net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> reload());
    }

    private static synchronized void reload() {
        var chances = ComposterBlock.COMPOSTABLES;
        for (var entry : changes.entrySet()) {
            var item = entry.getKey();
            var old = entry.getValue();
            Float current = chances.containsKey(item) ? chances.getFloat(item) : null;
            if (!java.util.Objects.equals(current, old.applied())) continue;
            if (old.previous() == null) chances.removeFloat(item);
            else chances.put(item, old.previous().floatValue());
        }
        changes.clear();

        for (var item : BuiltInRegistries.ITEM) {
            var chance = item.builtInRegistryHolder().tags().map(tag -> tag.location())
                    .filter(id -> id.getNamespace().equals(NetherAgriculture.ID) && id.getPath().startsWith(PREFIX))
                    .map(id -> parse(id.getPath().substring(PREFIX.length()))).filter(java.util.Objects::nonNull)
                    .min(Float::compare);
            if (chance.isEmpty()) continue;
            Float previous = chances.containsKey(item) ? chances.getFloat(item) : null;
            Float applied = chance.get() == 0 ? null : chance.get();
            changes.put(item, new Change(previous, applied));
            if (applied == null) chances.removeFloat(item);
            else chances.put(item, applied.floatValue());
        }
    }

    private static Float parse(String value) {
        try {
            float chance = Float.parseFloat(value);
            return chance >= 0 && chance <= 1 ? chance : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private NACompostables() {}
}
