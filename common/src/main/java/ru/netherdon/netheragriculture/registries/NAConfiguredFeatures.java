package ru.netherdon.netheragriculture.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.data.VegetationPatch;

public final class NAConfiguredFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOWING_FUNGUS = key("glowing_fungus");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_ROOTS_BONEMEAL = key("nether_roots_bonemeal");

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name)
    {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, NetherAgriculture.location(name));
    }

    public static void modify(Identifier name, ConfiguredFeature<?, ?> feature)
    {
        modify(VegetationPatch.bundled(name), feature);
    }

    public static void modify(VegetationPatch patch, ConfiguredFeature<?, ?> feature)
    {
        if (feature.config() instanceof NetherForestVegetationConfig config
                && config.stateProvider instanceof WeightedStateProvider provider)
            provider.weightedList = patch.apply(provider.weightedList);
    }
}
