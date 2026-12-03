package ru.netherdon.netheragriculture.fabric.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Abilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.netherdon.netheragriculture.fabric.flight.BlazeFlightGrant;

@Mixin(Player.class)
public abstract class PlayerFlightMixin {
    @Redirect(method = {"causeFallDamage", "hasEnoughFoodToDoExhaustiveManoeuvres"}, at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z"), require = 2)
    private boolean netheragriculture$canFly(Abilities abilities) {
        return BlazeFlightGrant.canFly(abilities);
    }
}
