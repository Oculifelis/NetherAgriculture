package ru.netherdon.netheragriculture.services.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import org.jetbrains.annotations.Nullable;

public final class CropServiceImpl
{
    public static boolean canGrow(ServerLevel level, BlockPos pos, BlockState state, boolean grown)
    {
        return ForgeHooks.onCropsGrowPre(level, pos, state, grown);
    }

    public static void onGrowPost(ServerLevel level, BlockPos pos, BlockState state)
    {
        ForgeHooks.onCropsGrowPost(level, pos, state);
    }

    @Nullable
    public static Boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction direction, BlockState plantState)
    {
        if (plantState.getBlock() instanceof IPlantable plant && state.canSustainPlant(level, pos, direction, plant))
        {
            return true;
        }
        return null;
    }
}
