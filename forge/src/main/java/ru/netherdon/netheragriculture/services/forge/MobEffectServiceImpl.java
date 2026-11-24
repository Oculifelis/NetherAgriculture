package ru.netherdon.netheragriculture.services.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import ru.netherdon.netheragriculture.effects.BlazeFlightEffect;

public final class MobEffectServiceImpl {
    public static void fireBlazeFlightTick(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player && !player.getAbilities().mayfly) {
            player.getPersistentData().putBoolean("netheragriculture:blaze_flight_grant", true);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    public static MobEffect modifyBlazeFlight(BlazeFlightEffect effect) {
        return effect;
    }
}
