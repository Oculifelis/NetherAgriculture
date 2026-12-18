package ru.netherdon.netheragriculture.forge.events;

import net.minecraft.core.Direction;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.level.BlockEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.events.BlockEventHandler;
import ru.netherdon.netheragriculture.registries.NABlocks;

import java.util.Map;

@EventBusSubscriber(modid = NetherAgriculture.ID, bus = EventBusSubscriber.Bus.FORGE)
public final class BlockEventHandlerImpl
{
    private static final Lazy<Map<Block, Block>> MY_STRIPPABLES = Lazy.of(() -> Map.of(
        NABlocks.GLOWING_STEM.value(), NABlocks.STRIPPED_GLOWING_STEM.value(),
        NABlocks.GLOWING_HYPHAE.value(), NABlocks.STRIPPED_GLOWING_HYPHAE.value()
    ));

    @SubscribeEvent
    public static void hoeTillModification(BlockEvent.BlockToolModificationEvent event)
    {
        if (event.getToolAction() == ToolActions.HOE_TILL)
        {
            BlockState state = BlockEventHandler.hoeTill(event.getState(), event.getContext());
            if (state != null)
            {
                event.setFinalState(state);
            }
        }
        else if (event.getToolAction() == ToolActions.AXE_STRIP)
        {
            BlockState originalState = event.getState();
            if (MY_STRIPPABLES.get().containsKey(originalState.getBlock()))
            {
                Block strippedBlock = MY_STRIPPABLES.get().get(originalState.getBlock());
                BlockState newState = strippedBlock
                    .defaultBlockState()
                    .setValue(
                        RotatedPillarBlock.AXIS,
                        event.getState().getValue(RotatedPillarBlock.AXIS)
                    );
                event.setFinalState(newState);
            }
        }
    }

    @SubscribeEvent
    public static void applyBoneMeal(BonemealEvent event)
    {
        if (BlockEventHandler.applyBoneMeal(event.getBlock(), event.getLevel(), event.getPos()))
        {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.ALLOW);
        }
    }
}
