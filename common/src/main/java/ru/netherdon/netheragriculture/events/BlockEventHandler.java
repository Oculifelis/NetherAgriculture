package ru.netherdon.netheragriculture.events;

import ru.netherdon.netheragriculture.data.CropConversions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ParticleUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.netherdon.netheragriculture.blocks.NetherFarmlandBlock;

import java.util.Map;

public final class BlockEventHandler
{
    @Nullable
    public static BlockState hoeTill(BlockState state)
    {
        Block result = CropConversions.FARMLANDS.get(state.getBlock());
        return result == null ? null : result.defaultBlockState();
    }

    /** Tilling needs a side or top click and room above, or the farmland would turn to netherrack at once. */
    @Nullable
    public static BlockState hoeTill(BlockState state, UseOnContext context)
    {
        BlockState farmland = hoeTill(state);
        return farmland != null && context.getClickedFace() != Direction.DOWN
            && farmland.canSurvive(context.getLevel(), context.getClickedPos()) ? farmland : null;
    }

    public static boolean applyBoneMeal(BlockState state, Level level, BlockPos pos, ItemStack boneMealStack)
    {
        Block originalBlock = state.getBlock();
        DoublePlantBlock doublePlant = CropConversions.TALL_PLANTS.get(originalBlock);
        BlockState doublePlantState = doublePlant == null ? null : doublePlant.defaultBlockState();
        if (doublePlantState != null && doublePlantState.canSurvive(level, pos) && level.isEmptyBlock(pos.above()))
        {
            if (level.isClientSide())
            {
                ParticleUtils.spawnParticleInBlock(level, pos, 15, ParticleTypes.HAPPY_VILLAGER);
            }
            else
            {
                DoublePlantBlock.placeAt(level, doublePlantState, pos, 2);
                boneMealStack.shrink(1);
            }

            return true;
        }

        return false;
    }
}
