package ru.netherdon.netheragriculture.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import ru.netherdon.netheragriculture.client.particles.options.GlowingSporeAirParticleOptions;
import ru.netherdon.netheragriculture.services.RegistryManager;

import java.util.function.Supplier;

public final class NAParticleTypes
{
    public static final IRegistryProvider<ParticleType<?>> REGISTER = RegistryManager.getOrCreate(BuiltInRegistries.PARTICLE_TYPE);

    public static final Holder<SimpleParticleType> FLAME_EFFECT = REGISTER.register("flame_effect", () -> new SimpleParticleType(false));
    public static final Holder<ParticleType<GlowingSporeAirParticleOptions>> GLOWING_SPORE_AIR = REGISTER.register("glowing_spore_air",
        () -> of(GlowingSporeAirParticleOptions.CODEC, GlowingSporeAirParticleOptions.DESERIALIZER)
    );
    public static final Holder<SimpleParticleType> GLOWING_SPORES_MARKER = REGISTER.register("glowing_spores_marker", () -> new SimpleParticleType(false));

    private static <T extends ParticleOptions> ParticleType<T> of(Codec<T> codec, ParticleOptions.Deserializer<T> deserializer)
    {
        return new ParticleType<T>(false, deserializer)
        {
            @Override
            public Codec<T> codec()
            {
                return codec;
            }

        };
    }

    public static void initialize() {}
}
