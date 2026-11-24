package ru.netherdon.netheragriculture.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ru.netherdon.netheragriculture.data.BrewingRule;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;

public final class NetherBrewing {
    private static final ThreadLocal<RegistryAccess> WORLD = new ThreadLocal<>();

    private NetherBrewing() {}

    public static PotionBrewing bootstrap(RegistryAccess registries, FeatureFlagSet flags, Operation<PotionBrewing> original) {
        RegistryAccess previous = WORLD.get();
        WORLD.set(registries);
        try {
            return original.call(flags);
        } finally {
            if (previous == null) WORLD.remove();
            else WORLD.set(previous);
        }
    }

    static void addMixes(PotionBrewing.Builder builder) {
        RegistryAccess registries = WORLD.get();
        if (registries != null) BrewingRule.addMixes(builder, registries);
    }
}
