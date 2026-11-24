package ru.netherdon.netheragriculture.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OverlayFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.data.VegetationPatch;

import java.util.function.Function;

public final class NAConfiguredFeatures
{
    public static final ResourceKey<Feature> GLOWING_FUNGUS = key("glowing_fungus");
    public static final ResourceKey<Feature> NETHER_ROOTS_BONEMEAL = key("nether_roots_bonemeal");

    private static ResourceKey<Feature> key(String name)
    {
        return ResourceKey.create(Registries.FEATURE, NetherAgriculture.location(name));
    }

    public static Feature modify(Identifier name, Feature feature)
    {
        return modify(VegetationPatch.bundled(name), feature);
    }

    public static Feature modify(VegetationPatch patch, Feature feature)
    {
        if (patch.rules().isEmpty()) return feature;
        return rewrite(feature, simple -> {
            if (!(simple.toPlace().value() instanceof WeightedStateProvider provider)) return simple;
            var states = patch.apply(provider.weightedList());
            if (states == provider.weightedList()) return simple;
            return new SimpleBlockFeature(Holder.direct(new WeightedStateProvider(states)), simple.scheduleTick());
        });
    }

    private static Feature rewrite(Feature feature, Function<SimpleBlockFeature, Feature> fn)
    {
        if (feature instanceof SimpleBlockFeature simple)
        {
            return fn.apply(simple);
        }
        if (feature instanceof OverlayFeature overlay)
        {
            boolean changed = false;
            java.util.List<Holder<PlacedFeature>> list = new java.util.ArrayList<>();
            for (Holder<PlacedFeature> holder : overlay.features())
            {
                Holder<PlacedFeature> out = holder;
                if (holder.kind() == Holder.Kind.DIRECT)
                {
                    PlacedFeature placed = holder.value();
                    Holder<Feature> inner = placed.feature();
                    if (inner.kind() == Holder.Kind.DIRECT)
                    {
                        Feature rewritten = rewrite(inner.value(), fn);
                        if (rewritten != inner.value())
                        {
                            out = Holder.direct(new PlacedFeature(Holder.direct(rewritten), placed.placement()));
                            changed = true;
                        }
                    }
                }
                list.add(out);
            }
            return changed ? new OverlayFeature(HolderSet.direct(list)) : feature;
        }
        return feature;
    }

}
