package ru.netherdon.netheragriculture.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.netherdon.netheragriculture.registries.NATags;

// Fabric ignores the "remove" list in minecraft:bee_growables, so Nether crops stay growable through #minecraft:crops.
// Matches NeoForge, where that list keeps bees from growing them.
@Mixin(targets = "net.minecraft.world.entity.animal.bee.Bee$BeeGrowCropGoal")
public class BeeGrowCropGoalMixin
{
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean netheragriculture$skipNetherCrops(BlockState state, TagKey<Block> tag, Operation<Boolean> original)
    {
        return original.call(state, tag) && !state.is(NATags.Blocks.NETHER_CROPS);
    }
}
