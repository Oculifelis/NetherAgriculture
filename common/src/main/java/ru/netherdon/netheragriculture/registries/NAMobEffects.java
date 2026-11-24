package ru.netherdon.netheragriculture.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import ru.netherdon.netheragriculture.effects.BlazeFlightEffect;
import ru.netherdon.netheragriculture.effects.WarpMobEffect;
import ru.netherdon.netheragriculture.services.MobEffectService;
import ru.netherdon.netheragriculture.services.RegistryManager;

public final class NAMobEffects
{
    public static final IRegistryProvider<MobEffect> REGISTER = RegistryManager.getOrCreate(BuiltInRegistries.MOB_EFFECT);

    public static final Holder<MobEffect> BLAZE_FLIGHT =
        REGISTER.register("blaze_flight", () ->
            MobEffectService.modifyBlazeFlight(new BlazeFlightEffect(MobEffectCategory.BENEFICIAL, 0xE65F00))
        );

    public static final Holder<MobEffect> INTERNAL_HEAT =
        REGISTER.register("internal_heat", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFF3C00) {
            @Override public boolean isDurationEffectTick(int duration, int amplifier) { return true; }

            @Override
            public void applyEffectTick(net.minecraft.world.entity.LivingEntity entity, int amplifier) {
                var effect = entity.getEffect(this);
                if (entity.level() instanceof net.minecraft.server.level.ServerLevel level && effect != null && effect.isVisible()
                        && entity.getRandom().nextInt(effect.isAmbient() ? 15 : 5) == 0) {
                    level.sendParticles(NAParticleTypes.FLAME_EFFECT.value(), entity.getRandomX(0.5), entity.getRandomY(),
                        entity.getRandomZ(0.5), 1, 0, 0, 0, 0);
                }
            }
        });

    public static final Holder<MobEffect> WARP =
        REGISTER.register("warp", () -> new WarpMobEffect(MobEffectCategory.HARMFUL, 0x25C4CB));

    public static final Holder<MobEffect> LONG_LEGS =
        REGISTER.register("long_legs", () ->
            new MobEffect(MobEffectCategory.BENEFICIAL, 0xD2FF00) {}
                .addAttributeModifier(
                    net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(),
                    "e467b884-fc18-39b8-b2a9-e1ee24c549fa",
                    0.9f,
                    AttributeModifier.Operation.ADDITION
                )
        );


    public static void initialize() {}
}
