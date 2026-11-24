package ru.netherdon.netheragriculture.forge.mixin;

import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WeightedStateProvider.class)
public interface WeightedStateAccess
{
    @Accessor("weightedList")
    SimpleWeightedRandomList<BlockState> netheragriculture$getStates();

    @Mutable
    @Accessor("weightedList")
    void netheragriculture$setStates(SimpleWeightedRandomList<BlockState> states);
}
