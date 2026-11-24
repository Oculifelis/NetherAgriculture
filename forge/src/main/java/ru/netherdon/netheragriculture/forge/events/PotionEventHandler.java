package ru.netherdon.netheragriculture.forge.events;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.registries.NAPotions;

@EventBusSubscriber(modid = NetherAgriculture.ID, bus = EventBusSubscriber.Bus.MOD)
public final class PotionEventHandler
{
    @SubscribeEvent
    public static void registerRecipes(FMLCommonSetupEvent event)
    {
        event.enqueueWork(NAPotions::registerRecipes);
    }
}
