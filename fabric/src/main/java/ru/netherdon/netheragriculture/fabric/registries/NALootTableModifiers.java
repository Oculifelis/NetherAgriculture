package ru.netherdon.netheragriculture.fabric.registries;

import com.google.common.collect.ImmutableList;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import java.util.LinkedHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.settings.common.LootModifierSettings;
import ru.netherdon.netheragriculture.misc.LootTableHelper;
import ru.netherdon.netheragriculture.registries.NAPiglinBartering;

import java.util.Map;

import static ru.netherdon.netheragriculture.registries.LootTableNames.*;

public final class NALootTableModifiers
{
    public static void initialize()
    {
        DynamicRegistries.register(FabricLootEdit.REGISTRY, FabricLootEdit.CODEC);
        LootTableEvents.MODIFY.register(NALootTableModifiers::modify);
    }

    private static void modify(ResourceKey<LootTable> key, LootTable.Builder builder, LootTableSource source, HolderLookup.Provider registries)
    {
        if (!source.isBuiltin())
        {
            return;
        }

        if (key.identifier().equals(PIGLIN_BARTERING) && config().isPiglinBarteringEnabled()) {
            var pools = builder.pools.build();
            if (!pools.isEmpty()) LootTableHelper.extendLootPool(pools.getFirst(), NAPiglinBartering.getAdditionalEntries(registries));
        }

        var entry = ResourceKey.create(FabricLootEdit.REGISTRY, key.identifier());
        registries.lookup(FabricLootEdit.REGISTRY).flatMap(table -> table.get(entry)).ifPresent(holder -> {
            var edit = holder.value();
            if (!edit.enabled(config())) return;
            edit.extraPool().ifPresent(id -> builder.withPool(LootPool.lootPool().add(reference(id))));
            if (edit.replacements().isEmpty()) return;
            Map<Item, Modifier> changes = new LinkedHashMap<>();
            edit.replacements().forEach((item, rule) -> {
                var change = toItem(rule.result());
                changes.put(item, rule.removeSmelting() ? all(change, removeSmelting()) : change);
            });
            replaceItem(builder, changes);
        });
    }

    private static Modifier all(Modifier... modifiers)
    {
        return (loot) ->
        {
            for (Modifier modifier : modifiers)
            {
                loot = modifier.modify(loot);
            }
            return loot;
        };
    }

    private static Modifier toItem(Holder<Item> item)
    {
        return (loot) ->
        {
            loot.item = item;
            return loot;
        };
    }

    private static Modifier removeSmelting()
    {
        return (loot) ->
        {
            ImmutableList.Builder<LootItemFunction> newFunctions = ImmutableList.builder();
            for (LootItemFunction function : loot.functions)
            {
                if (!(function instanceof SmeltItemFunction))
                {
                    newFunctions.add(function);
                }
            }
            loot.functions = newFunctions.build();
            return loot;
        };
    }

    private static void replaceItem(LootTable.Builder tableBuilder, Map<Item, Modifier> modifiers)
    {
        tableBuilder.modifyPools((poolBuilder) ->
        {
            ImmutableList<LootPoolEntryContainer> oldEntries = poolBuilder.entries.build();
            poolBuilder.entries = ImmutableList.builder();

            for (LootPoolEntryContainer container : oldEntries)
            {
                poolBuilder.add(container);
                if (container instanceof LootItem lootItem && modifiers.containsKey(lootItem.item.value()))
                {
                    poolBuilder.add(modifiers.get(lootItem.item.value()).modify(lootItem));
                }
                else
                {
                    poolBuilder.add(container);
                }
            }
        });
    }

    private static ResourceKey<LootTable> key(Identifier name)
    {
        return ResourceKey.create(Registries.LOOT_TABLE, name);
    }

    private static LootModifierSettings config()
    {
        return NACommonConfig.get().overrides.lootModifier();
    }

    private static LootPoolSingletonContainer.Builder<?> reference(Identifier name)
    {
        return NestedLootTable.lootTableReference(key(name));
    }

    private interface Modifier
    {
        public LootItem modify(LootItem loot);
    }
}
