package ru.netherdon.netheragriculture.forge.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import ru.netherdon.netheragriculture.registries.IRegistryProvider;

import java.util.function.Function;

public record RegistryProvider<T>(DeferredRegister<T> deferredRegister) implements IRegistryProvider<T>
{
    @SuppressWarnings("unchecked")
    @Override
    public <V extends T> Holder<V> register(String name, Function<ResourceLocation, V> registryObject)
    {
        ResourceLocation id = new ResourceLocation(ru.netherdon.netheragriculture.NetherAgriculture.ID, name);
        return new RegisteredHolder<>(this.deferredRegister.register(name, () -> registryObject.apply(id)));
    }

    @Override
    public ResourceKey<? extends Registry<T>> getKey()
    {
        return this.deferredRegister.getRegistryKey();
    }
}
