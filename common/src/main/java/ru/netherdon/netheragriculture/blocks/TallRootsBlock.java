package ru.netherdon.netheragriculture.blocks;

import ru.netherdon.netheragriculture.registries.NATags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

public class TallRootsBlock extends DoublePlantBlock
{
    public static final MapCodec<TallRootsBlock> CODEC = Block.simpleCodec(TallRootsBlock::new);

    public TallRootsBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos)
    {
        return state.is(NATags.Blocks.WILD_PLANT_SOILS) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public MapCodec<? extends TallRootsBlock> codec()
    {
        return CODEC;
    }
}
