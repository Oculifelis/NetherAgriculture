package ru.netherdon.netheragriculture.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import ru.netherdon.netheragriculture.data.ItemProfile;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import ru.netherdon.netheragriculture.NetherAgriculture;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class NACompostables
{
    public static Map<Holder<? extends Item>, Integer> entries()
    {
        Map<Holder<? extends Item>, Integer> map = new LinkedHashMap<>();

        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(NetherAgriculture.ID)) continue;
            ItemProfile.bundledIfPresent(id.getPath()).flatMap(ItemProfile::compostProvider).ifPresent(provider -> {
                String prefix = "compostable/chance_";
                if (provider.getNamespace().equals(NetherAgriculture.ID) && provider.getPath().startsWith(prefix))
                    map.put(item.builtInRegistryHolder(), Integer.parseInt(provider.getPath().substring(prefix.length())));
            });
        }
        return map;
    }

    public static void forEach(BiConsumer<Item, Compostable> consumer)
    {
        entries().forEach((item, percent) -> consumer.accept(item.value(), new Compostable(key(percent))));
    }

    public static void apply(DataComponentMap.Builder builder, Compostable compostable)
    {
        builder.set(DataComponents.COMPOSTABLE, compostable);
    }

    private static ResourceKey<ContextIntProvider> key(int percent)
    {
        return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.fromNamespaceAndPath(NetherAgriculture.ID, "compostable/chance_" + percent));
    }
}
