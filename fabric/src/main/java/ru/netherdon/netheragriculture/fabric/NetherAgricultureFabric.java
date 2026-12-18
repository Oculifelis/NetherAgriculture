package ru.netherdon.netheragriculture.fabric;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import ru.netherdon.netheragriculture.data.CropConversions;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import ru.netherdon.netheragriculture.data.ItemProfile;
import ru.netherdon.netheragriculture.data.BrewingRule;
import ru.netherdon.netheragriculture.registries.NAPiglinBartering;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.config.ModConfig;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.NACommonConfig;
import ru.netherdon.netheragriculture.config.NAServerConfig;
import ru.netherdon.netheragriculture.fabric.registries.NABiomeModifiers;
import ru.netherdon.netheragriculture.fabric.registries.NACompostables;
import ru.netherdon.netheragriculture.fabric.registries.NALootTableModifiers;
import ru.netherdon.netheragriculture.fabric.registries.NAResourceConditions;
import ru.netherdon.netheragriculture.items.StriderTreatItem;
import ru.netherdon.netheragriculture.registries.NABlocks;
import ru.netherdon.netheragriculture.registries.NAItems;
import ru.netherdon.netheragriculture.registries.NAPotions;

public final class NetherAgricultureFabric implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        NetherAgriculture.initialize();
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> CropConversions.reload());
        DynamicRegistries.registerSynced(ItemProfile.REGISTRY, ItemProfile.CODEC);
        DynamicRegistries.register(NAPiglinBartering.REGISTRY, NAPiglinBartering.CODEC);
        DynamicRegistries.registerSynced(BrewingRule.REGISTRY, BrewingRule.CODEC);
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(item -> true, ItemProfile::apply));
        NABiomeModifiers.initialize();
        NALootTableModifiers.initialize();
        NACompostables.initialize();
        NAResourceConditions.initialize();

        ConfigRegistry.INSTANCE.register(NetherAgriculture.ID, ModConfig.Type.SERVER, NAServerConfig.getSpec(), NAServerConfig.FILE_NAME);
        ConfigRegistry.INSTANCE.register(NetherAgriculture.ID, ModConfig.Type.COMMON, NACommonConfig.getSpec(), NACommonConfig.FILE_NAME);

        FabricPotionBrewingBuilder.BUILD.register(NetherBrewing::addMixes);
        // Matches the NeoForge furnace_fuels data map.
        FuelValueEvents.BUILD.register((builder, context) -> builder.add(NAItems.BLAZE_FRUIT.value(), 2000));

        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
        {
            ItemStack stack = player.getItemInHand(hand);
            return StriderTreatItem.mobInteract(stack, level, entity, player);
        });

    }
}
