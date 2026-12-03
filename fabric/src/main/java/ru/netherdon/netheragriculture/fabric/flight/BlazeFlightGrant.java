package ru.netherdon.netheragriculture.fabric.flight;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

/** Blaze Flight owns a transient permission alongside the ordinary saved flight flag. */
public interface BlazeFlightGrant {
    boolean netheragriculture$hasBlazeFlight();
    void netheragriculture$setBlazeFlight(boolean active);

    static boolean canFly(Abilities abilities) {
        return abilities.mayfly || ((BlazeFlightGrant) abilities).netheragriculture$hasBlazeFlight();
    }

    static void update(ServerPlayer player, boolean active) {
        Abilities abilities = player.getAbilities();
        BlazeFlightGrant grant = (BlazeFlightGrant) abilities;
        if (grant.netheragriculture$hasBlazeFlight() == active) return;

        grant.netheragriculture$setBlazeFlight(active);
        if (!canFly(abilities)) abilities.flying = false;
        player.onUpdateAbilities();
    }
}
