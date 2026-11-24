package ru.netherdon.netheragriculture.mixin;

import net.minecraft.world.entity.monster.Strider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.netherdon.netheragriculture.registries.NAMobEffects;

@Mixin(Strider.class)
abstract class StriderMixin {
    /** Vanilla persists active effects and sends its cold flag to tracking clients. */
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Strider;setSuffocating(Z)V"))
    private boolean netheragriculture$applyWarmth(boolean cold) {
        Strider strider = (Strider) (Object) this;
        if (strider.level().isClientSide) return strider.isSuffocating();
        return cold && !strider.hasEffect(NAMobEffects.INTERNAL_HEAT.value());
    }
}
