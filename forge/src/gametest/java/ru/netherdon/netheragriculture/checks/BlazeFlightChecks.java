package ru.netherdon.netheragriculture.checks;

import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Abilities;
import ru.netherdon.netheragriculture.registries.NAMobEffects;

final class BlazeFlightChecks {
    static void run(ServerPlayer player) {
        var abilities = player.getAbilities();
        var effect = NAMobEffects.BLAZE_FLIGHT.value();
        // One grant already active, another arriving during the potion, and the potion alone.
        for (int provider = 0; provider < 3; provider++) {
            abilities.mayfly = provider == 0;
            abilities.flying = abilities.mayfly;
            player.addEffect(new MobEffectInstance(effect, 200));
            require(new ClientboundPlayerAbilitiesPacket(abilities).canFly(), "Flight advertised to client");
            require(abilities.mayfly == (provider == 0), "Potion never writes the shared permission");
            var request = new Abilities();
            request.flying = true;
            player.connection.handlePlayerAbilities(new ServerboundPlayerAbilitiesPacket(request));
            require(abilities.flying, "Server accepted flight during effect");
            if (provider == 1) abilities.mayfly = true;
            player.removeEffect(effect);
            boolean remains = provider < 2;
            require(new ClientboundPlayerAbilitiesPacket(abilities).canFly() == remains, "Correct flight after removal");
            require(abilities.flying == remains && abilities.mayfly == remains, "Keep independent airborne grant");
            player.connection.handlePlayerAbilities(new ServerboundPlayerAbilitiesPacket(request));
            require(abilities.flying == remains, "Server validates flight after removal");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
