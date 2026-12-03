package ru.netherdon.netheragriculture.fabric.mixin;

import java.util.Collection;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.netherdon.netheragriculture.fabric.flight.BlazeFlightGrant;
import ru.netherdon.netheragriculture.registries.NAMobEffects;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void netheragriculture$addFlight(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        if (effect.is(NAMobEffects.BLAZE_FLIGHT)) {
            BlazeFlightGrant.update((ServerPlayer) (Object) this, true);
        }
    }

    @Inject(method = "onEffectsRemoved", at = @At("TAIL"))
    private void netheragriculture$removeFlight(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        if (effects.stream().anyMatch(effect -> effect.is(NAMobEffects.BLAZE_FLIGHT))) {
            BlazeFlightGrant.update((ServerPlayer) (Object) this, false);
        }
    }
}
