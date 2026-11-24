package ru.netherdon.netheragriculture.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class GlowingFungusBlock extends FungusBlock
{
    protected final ResourceKey<ConfiguredFeature<?, ?>> feature;

    protected GlowingFungusBlock(ResourceKey<ConfiguredFeature<?, ?>> resourceKey, Properties properties)
    {
        super(properties, resourceKey, Blocks.CRIMSON_NYLIUM);
        this.feature = resourceKey;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState, boolean isClient)
    {
        BlockState blockState2 = levelReader.getBlockState(blockPos.below());
        return blockState2.is(BlockTags.NYLIUM);
    }
}
