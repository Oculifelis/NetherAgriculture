package ru.netherdon.netheragriculture.fabric.mixin;

import net.minecraft.world.entity.player.Abilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.netherdon.netheragriculture.fabric.flight.BlazeFlightGrant;

@Mixin(Abilities.class)
public abstract class AbilitiesMixin implements BlazeFlightGrant {
    @Unique private boolean netheragriculture$blazeFlight;

    @Override
    public boolean netheragriculture$hasBlazeFlight() {
        return netheragriculture$blazeFlight;
    }

    @Override
    public void netheragriculture$setBlazeFlight(boolean active) {
        netheragriculture$blazeFlight = active;
    }
}
