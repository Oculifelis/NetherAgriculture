package ru.netherdon.netheragriculture.events;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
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

    /** Tilling needs a side or top click and room above, or the farmland would turn to netherrack at once. */
    @Nullable
    public static BlockState hoeTill(BlockState state, UseOnContext context)
    {
        BlockState farmland = hoeTill(state);
        return farmland != null && context.getClickedFace() != Direction.DOWN
            && farmland.canSurvive(context.getLevel(), context.getClickedPos()) ? farmland : null;
    }

    public static boolean applyBoneMeal(BlockState state, Level level, BlockPos pos)
    {
        Block originalBlock = state.getBlock();
        DoublePlantBlock doublePlant = DOUBLE_PLANTS.get().get(originalBlock);
        BlockState doublePlantState = doublePlant == null ? null : doublePlant.defaultBlockState();
        if (doublePlantState != null && doublePlantState.canSurvive(level, pos) && level.isEmptyBlock(pos.above()))
        {
            if (!level.isClientSide)
            {
                DoublePlantBlock.placeAt(level, doublePlantState, pos, 2);
            }

            return true;
        }

        return false;
    }
}
