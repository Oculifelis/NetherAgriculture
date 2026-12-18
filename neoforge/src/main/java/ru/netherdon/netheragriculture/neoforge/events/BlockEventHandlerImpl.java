package ru.netherdon.netheragriculture.neoforge.events;

import net.minecraft.core.Direction;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import ru.netherdon.netheragriculture.data.CropConversions;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.events.BlockEventHandler;
import ru.netherdon.netheragriculture.registries.NABlocks;

import java.util.Map;

@EventBusSubscriber(modid = NetherAgriculture.ID)
public final class BlockEventHandlerImpl
{
    @SubscribeEvent
    private static void hoeTillModification(BlockEvent.BlockToolModificationEvent event)
    {
        if (event.getItemAbility() == ItemAbilities.HOE_TILL)
        {
            BlockState state = BlockEventHandler.hoeTill(event.getState(), event.getContext());
            if (state != null)
            {
                event.setFinalState(state);
            }
        }
        else if (event.getItemAbility() == ItemAbilities.AXE_STRIP)
        {
            BlockState originalState = event.getState();
            Block strippedBlock = CropConversions.STRIPPED_LOGS.get(originalState.getBlock());
            if (strippedBlock != null)
            {
                var newState = strippedBlock.defaultBlockState();
                var axis = RotatedPillarBlock.AXIS;
                if (newState.hasProperty(axis) && originalState.hasProperty(axis))
                    newState = newState.setValue(axis, originalState.getValue(axis));
                event.setFinalState(newState);
            }
        }
    }

    @SubscribeEvent
    private static void applyBoneMeal(BonemealEvent event)
    {
        if (BlockEventHandler.applyBoneMeal(event.getState(), event.getLevel(), event.getPos(), event.getStack()))
        {
            event.setSuccessful(true);
        }
    }
}
