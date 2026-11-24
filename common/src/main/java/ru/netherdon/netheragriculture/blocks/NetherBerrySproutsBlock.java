package ru.netherdon.netheragriculture.blocks;

import ru.netherdon.netheragriculture.registries.NATags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NetherBerrySproutsBlock extends VegetationBlock
{
    public static final MapCodec<NetherBerrySproutsBlock> CODEC = Block.simpleCodec(NetherBerrySproutsBlock::new);

    protected static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 4, 14);

    public NetherBerrySproutsBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos)
    {
        return state.is(NATags.Blocks.WILD_PLANT_SOILS) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public MapCodec<? extends NetherBerrySproutsBlock> codec()
    {
        return CODEC;
    }
}
