package ru.netherdon.netheragriculture.forge.registries;

import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.forge.loot.AddTableLootModifier;
import ru.netherdon.netheragriculture.forge.loot.ReplaceItemLootModifier;

public final class NALootModifiers
{
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, NetherAgriculture.ID);

    public static void register(IEventBus bus)
    {
        TYPES.register("replace_item", () -> ReplaceItemLootModifier.CODEC);
        TYPES.register("add_table", () -> AddTableLootModifier.CODEC);
        TYPES.register(bus);
    }
}
