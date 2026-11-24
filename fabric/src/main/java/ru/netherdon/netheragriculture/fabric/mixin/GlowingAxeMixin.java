package ru.netherdon.netheragriculture.fabric.mixin;

import ru.netherdon.netheragriculture.data.CropConversions;
import java.util.Optional;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AxeItem.class)
public abstract class GlowingAxeMixin {
    @Inject(method = "getStripped", at = @At("HEAD"), cancellable = true)
    private void netheragriculture$strip(BlockState state, CallbackInfoReturnable<Optional<BlockState>> callback) {
        var target = CropConversions.STRIPPED_LOGS.get(state.getBlock());
        if (target == null) return;
        var result = target.defaultBlockState();
        var axis = RotatedPillarBlock.AXIS;
        if (result.hasProperty(axis) && state.hasProperty(axis)) result = result.setValue(axis, state.getValue(axis));
        callback.setReturnValue(Optional.of(result));
    }
}
