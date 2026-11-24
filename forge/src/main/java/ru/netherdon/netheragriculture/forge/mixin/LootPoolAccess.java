package ru.netherdon.netheragriculture.forge.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LootPool.class)
public interface LootPoolAccess
{
    @Accessor("entries")
    LootPoolEntryContainer[] netheragriculture$getEntries();

    @Mutable
    @Accessor("entries")
    void netheragriculture$setEntries(LootPoolEntryContainer[] entries);
}
