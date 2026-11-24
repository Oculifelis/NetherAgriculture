package ru.netherdon.netheragriculture.events;

import ru.netherdon.netheragriculture.data.CropConversions;
import net.minecraft.core.BlockPos;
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
    public static Map<Block, NetherFarmlandBlock> farmlands()
    {
        var defaults = new java.util.LinkedHashMap<Block, NetherFarmlandBlock>();
        CropConversions.FARMLANDS.forEach((from, to) -> {
            if (to instanceof NetherFarmlandBlock field) defaults.put(from, field);
        });
        return java.util.Collections.unmodifiableMap(defaults);
    }

    @Nullable
    public static BlockState hoeTill(BlockState state)
    {
        Block result = CropConversions.FARMLANDS.get(state.getBlock());
        return result == null ? null : result.defaultBlockState();
    }

    public static boolean applyBoneMeal(BlockState state, Level level, BlockPos pos, ItemStack boneMealStack)
    {
        Block originalBlock = state.getBlock();
        DoublePlantBlock doublePlant = CropConversions.TALL_PLANTS.get(originalBlock);
        if (doublePlant != null)
        {
            if (level.isClientSide())
            {
                ParticleUtils.spawnParticleInBlock(level, pos, 15, ParticleTypes.HAPPY_VILLAGER);
            }
            else
            {
                BlockState doublePlantState = doublePlant.defaultBlockState();
                if (doublePlantState.canSurvive(level, pos) && level.isEmptyBlock(pos.above()))
                {
                    DoublePlantBlock.placeAt(level, doublePlantState, pos, 2);
                }
                boneMealStack.shrink(1);
            }

            return true;
        }

        return false;
    }
}
