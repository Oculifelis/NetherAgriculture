package ru.netherdon.netheragriculture.services.forge;

import net.minecraft.core.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.forge.registries.RegistryProvider;
import ru.netherdon.netheragriculture.registries.IRegistryProvider;

import java.util.ArrayList;
import java.util.List;

public class RegistryManagerImpl
{
    private static final List<DeferredRegister<?>> DEFERRED_REGISTERS = new ArrayList<>();

    public static <T> IRegistryProvider<T> createProvider(Registry<T> registry)
    {
        DeferredRegister<T> deferredRegister = DeferredRegister.create(registry.key(), NetherAgriculture.ID);
        DEFERRED_REGISTERS.add(deferredRegister);
        return new RegistryProvider<>(deferredRegister);
    }

    public static void registerDeferredRegistries(IEventBus modEventBus)
    {
        DEFERRED_REGISTERS.forEach((register) -> register.register(modEventBus));
    }
}
