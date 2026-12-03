package ru.netherdon.netheragriculture.services.fabric;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import ru.netherdon.netheragriculture.effects.BlazeFlightEffect;
import ru.netherdon.netheragriculture.fabric.flight.BlazeFlightGrant;

public final class MobEffectServiceImpl {
    public static void fireBlazeFlightTick(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player) {
            // Restored effects can already be present when the player joins.
            BlazeFlightGrant.update(player, true);
        }
    }

    public static MobEffect modifyBlazeFlight(BlazeFlightEffect effect) {
        return effect;
    }
}
