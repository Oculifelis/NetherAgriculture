package ru.netherdon.netheragriculture.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import ru.netherdon.netheragriculture.data.CropConversions;
import ru.netherdon.netheragriculture.data.ItemProfile;
import ru.netherdon.netheragriculture.registries.NAPiglinBartering;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.NAServerConfig;
import ru.netherdon.netheragriculture.neoforge.registries.NADataLoadConditions;
import ru.netherdon.netheragriculture.neoforge.registries.NALootModifiers;
import ru.netherdon.netheragriculture.neoforge.registries.NAEntityAttachments;
import ru.netherdon.netheragriculture.services.neoforge.RegistryManagerImpl;

@Mod(NetherAgriculture.ID)
public class NetherAgricultureNeoForge
{
    public NetherAgricultureNeoForge(IEventBus modEventBus, ModContainer modContainer)
    {
        NAEntityAttachments.TYPES.register(modEventBus);
        NetherAgriculture.initialize();
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> CropConversions.reload());
        modEventBus.addListener((NewDatapackRegistryEvent event) ->
            {
                event.worldRegistry(ItemProfile.REGISTRY, ItemProfile.CODEC, ItemProfile.CODEC);
                event.worldRegistry(NAPiglinBartering.REGISTRY, NAPiglinBartering.CODEC);
            });
        modEventBus.addListener((ModifyDefaultComponentsEvent event) ->
            event.modifyMatching((item, components) -> true, ItemProfile::apply));
        NALootModifiers.initialize();
        NADataLoadConditions.initialize();
        RegistryManagerImpl.registerDeferredRegistries(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SYNCED, NAServerConfig.getSpec(), NAServerConfig.FILE_NAME);
        modContainer.registerConfig(ModConfig.Type.LOCAL, NACommonConfig.getSpec(), NACommonConfig.FILE_NAME);
    }

}
