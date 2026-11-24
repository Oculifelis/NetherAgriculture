package ru.netherdon.netheragriculture.forge.client;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.client.NetherAgricultureClient;
import ru.netherdon.netheragriculture.client.particles.IParticleProviderRegister;
import ru.netherdon.netheragriculture.compat.clothconfig.ConfigScreenLoader;
import ru.netherdon.netheragriculture.registries.NAWoodTypes;

import java.util.function.Function;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = NetherAgriculture.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class NetherAgricultureForgeClient
{
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event)
    {
        NetherAgricultureClient.initialize();

        final var configScreenLoader = ConfigScreenLoader.get();
        if (configScreenLoader != null)
        {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> configScreenLoader.apply(parent)));
        }

        event.enqueueWork(() ->
        {
            NetherAgricultureClient.registerScreens(MenuScreens::register);
            Sheets.addWoodType(NAWoodTypes.GLOWING);
        });
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event)
    {
        NetherAgricultureClient.registerParticleProviders(new IParticleProviderRegister()
        {
            @Override
            public <T extends ParticleOptions> void register(ParticleType<T> type, Function<SpriteSet, ParticleProvider<T>> factory)
            {
                event.registerSpriteSet(type, factory::apply);
            }
        });
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        NetherAgricultureClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
    }
}
