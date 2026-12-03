package ru.netherdon.netheragriculture.services.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import ru.netherdon.netheragriculture.effects.BlazeFlightEffect;
import ru.netherdon.netheragriculture.forge.flight.BlazeFlightGrant;

public final class MobEffectServiceImpl {
    public static void fireBlazeFlightTick(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player) {
            if (player.getPersistentData().contains("netheragriculture:blaze_flight_grant")) {
                player.getPersistentData().remove("netheragriculture:blaze_flight_grant");
            }
            // Restored effects can already be present when the player joins.
            BlazeFlightGrant.update(player, true);
        }
    }

    public static MobEffect modifyBlazeFlight(BlazeFlightEffect effect) {
        return effect;
    }
}
