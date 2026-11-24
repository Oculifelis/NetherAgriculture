package ru.netherdon.netheragriculture.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.netherdon.netheragriculture.config.NAServerConfig;
import ru.netherdon.netheragriculture.services.EntityService;
import ru.netherdon.netheragriculture.services.MobEffectService;

public class BlazeFlightEffect extends MobEffect
{
    public BlazeFlightEffect(MobEffectCategory mobEffectCategory, int color)
    {
        super(mobEffectCategory, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int tick)
    {
        MobEffectService.fireBlazeFlightTick(entity, tick);

        if (
            entity instanceof Player player
            && player.getAbilities().flying
            && !EntityService.isImmuneToFire(player)
            && entity.getRemainingFireTicks() <= 0
            && NAServerConfig.get().entity.isBurningFromBlazeFlightEnabled()
        )
        {
            player.setRemainingFireTicks(20);
        }

        super.applyEffectTick(entity, tick);
    }

    @Override
    public void removeAttributeModifiers(LivingEntity entity, net.minecraft.world.entity.ai.attributes.AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(entity, attributes, amplifier);
        if (entity instanceof net.minecraft.server.level.ServerPlayer player
                && player.getPersistentData().getBoolean("netheragriculture:blaze_flight_grant")) {
            player.getPersistentData().remove("netheragriculture:blaze_flight_grant");
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int i, int j)
    {
        return true;
    }
}
