package ru.netherdon.netheragriculture.events;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.netherdon.netheragriculture.blocks.NetherFarmlandBlock;
import ru.netherdon.netheragriculture.registries.NABlocks;

import java.util.Map;
import java.util.function.Supplier;

public final class BlockEventHandler
{
    private static final Supplier<Map<Block, NetherFarmlandBlock>> FARMLANDS = Suppliers.memoize(() -> ImmutableMap.of(
        Blocks.CRIMSON_NYLIUM, NABlocks.CRIMSON_FARMLAND.value(),
        Blocks.WARPED_NYLIUM, NABlocks.WARPED_FARMLAND.value()
    ));

    private static final Supplier<Map<Block, DoublePlantBlock>> DOUBLE_PLANTS = Suppliers.memoize(() -> ImmutableMap.of(
        Blocks.CRIMSON_ROOTS, NABlocks.TALL_CRIMSON_ROOTS.value(),
        Blocks.WARPED_ROOTS, NABlocks.TALL_WARPED_ROOTS.value()
    ));

    @Nullable
    public static BlockState hoeTill(BlockState state)
    {
        if (FARMLANDS.get().containsKey(state.getBlock()))
        {
            return FARMLANDS.get().get(state.getBlock()).defaultBlockState();
        }

        return null;
    }

    public static boolean applyBoneMeal(BlockState state, Level level, BlockPos pos)
    {
        Block originalBlock = state.getBlock();
        if (DOUBLE_PLANTS.get().containsKey(originalBlock))
        {
            if (!level.isClientSide)
            {
                DoublePlantBlock doublePlant = DOUBLE_PLANTS.get().get(originalBlock);
                BlockState doublePlantState = doublePlant.defaultBlockState();
                if (doublePlantState.canSurvive(level, pos) && level.isEmptyBlock(pos.above()))
                {
                    DoublePlantBlock.placeAt(level, doublePlantState, pos, 2);
                }
            }

            return true;
        }

        return false;
    }
}
