package ru.netherdon.netheragriculture.services;

import ru.netherdon.netheragriculture.services.forge.MobEffectServiceImpl;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Contract;
import ru.netherdon.netheragriculture.effects.BlazeFlightEffect;

public final class MobEffectService
{
    @Contract(pure = true)
    public static void fireBlazeFlightTick(LivingEntity entity, int tick)
    {
        MobEffectServiceImpl.fireBlazeFlightTick(entity, tick);
    }

    @Contract(pure = true)
    public static MobEffect modifyBlazeFlight(BlazeFlightEffect effect)
    {
        return MobEffectServiceImpl.modifyBlazeFlight(effect);
    }
}
