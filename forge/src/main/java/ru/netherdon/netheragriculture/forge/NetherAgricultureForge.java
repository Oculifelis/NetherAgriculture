package ru.netherdon.netheragriculture.forge;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import ru.netherdon.netheragriculture.registries.NAConfiguredFeatures;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.NAServerConfig;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import ru.netherdon.netheragriculture.forge.data.load_condition.FarmersDelightIntegrationCondition;
import ru.netherdon.netheragriculture.forge.registries.NALootModifiers;
import ru.netherdon.netheragriculture.services.forge.RegistryManagerImpl;

@Mod(NetherAgriculture.ID)
public class NetherAgricultureForge
{
    public NetherAgricultureForge(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();
        NetherAgriculture.initialize();
        NALootModifiers.register(modEventBus);
        MinecraftForge.EVENT_BUS.addListener(NetherAgricultureForge::prepareVegetation);
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(ForgeItemRules.INSTANCE));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> ForgeItemRules.INSTANCE.reset());
        MinecraftForge.EVENT_BUS.addListener(ForgeItemRules.INSTANCE::setFuelTime);
        modEventBus.addListener(NetherAgricultureForge::setup);
        RegistryManagerImpl.registerDeferredRegistries(modEventBus);

        context.registerConfig(ModConfig.Type.SERVER, NAServerConfig.getSpec(), NAServerConfig.FILE_NAME);
        context.registerConfig(ModConfig.Type.COMMON, NACommonConfig.getSpec(), NACommonConfig.FILE_NAME);
    }
    private static void setup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(() -> {
            CraftingHelper.register(FarmersDelightIntegrationCondition.SERIALIZER);
            ForgeItemRules.INSTANCE.loadDefaults();
        });
    }

    private static void prepareVegetation(ServerAboutToStartEvent event)
    {
        var registry = event.getServer().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        registry.entrySet().forEach(entry -> NAConfiguredFeatures.modify(entry.getKey().location(), entry.getValue()));
    }
}
