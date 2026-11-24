package ru.netherdon.netheragriculture.misc;

import java.util.Arrays;
import ru.netherdon.netheragriculture.forge.mixin.LootPoolAccess;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;

import java.util.List;

public final class LootTableHelper
{
    public static void extendLootPool(LootPool pool, List<LootPoolEntryContainer> newEntries)
    {
        LootPoolAccess access = (LootPoolAccess) pool;
        LootPoolEntryContainer[] original = access.netheragriculture$getEntries();
        LootPoolEntryContainer[] combined = Arrays.copyOf(original, original.length + newEntries.size());
        for (int i = 0; i < newEntries.size(); i++) combined[original.length + i] = newEntries.get(i);
        access.netheragriculture$setEntries(combined);
    }
}
