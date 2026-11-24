package ru.netherdon.netheragriculture.forge.events;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.LootTableLoadEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.misc.LootTableHelper;
import ru.netherdon.netheragriculture.registries.NAPiglinBartering;

import static ru.netherdon.netheragriculture.registries.LootTableNames.*;

@EventBusSubscriber(modid = NetherAgriculture.ID)
public class LootTableEventHandler
{
    @SubscribeEvent
    public static void modify(LootTableLoadEvent event)
    {
        if (event.getName().equals(PIGLIN_BARTERING) && NACommonConfig.get().overrides.lootModifier().isPiglinBarteringEnabled())
        {
            var pool = event.getTable().getPool("main");
            if (pool != null) LootTableHelper.extendLootPool(pool, NAPiglinBartering.getAdditionalEntries());
        }
    }
}
