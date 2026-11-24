package ru.netherdon.netheragriculture.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import ru.netherdon.netheragriculture.mixin.PotionBrewingAccess;
import net.minecraft.world.item.alchemy.Potions;
import ru.netherdon.netheragriculture.services.RegistryManager;

public final class NAPotions
{
    private static final IRegistryProvider<Potion> REGISTER = RegistryManager.getOrCreate(BuiltInRegistries.POTION);

    public static final Holder<Potion> BLAZE_FLIGHT = REGISTER.register("blaze_flight",
        () -> new Potion(new MobEffectInstance(NAMobEffects.BLAZE_FLIGHT.value(), 900))
    );

    public static final Holder<Potion> WARP = REGISTER.register("warp",
        () -> new Potion(new MobEffectInstance(NAMobEffects.WARP.value(), 3600))
    );

    public static void registerRecipes()
    {
        PotionBrewingAccess.netheragriculture$addMix(Potions.SLOW_FALLING, NAItems.BLAZING_GOLDEN_LOTHUN.value(), BLAZE_FLIGHT.value());
        PotionBrewingAccess.netheragriculture$addMix(Potions.AWKWARD, NAItems.WARPED_BERRY.value(), WARP.value());
    }

    public static void initialize() {}
}
