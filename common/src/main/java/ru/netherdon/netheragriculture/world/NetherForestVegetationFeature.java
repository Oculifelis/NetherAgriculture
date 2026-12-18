package ru.netherdon.netheragriculture.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;
import ru.netherdon.netheragriculture.registries.NATags;

// Same placement logic as the vanilla nether_forest_vegetation feature, but the ground under the patch
// is read from the netheragriculture:wild_plant_soils tag instead of minecraft:nylium.
public class NetherForestVegetationFeature extends Feature<NetherForestVegetationConfig>
{
    public NetherForestVegetationFeature(Codec<NetherForestVegetationConfig> codec)
    {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NetherForestVegetationConfig> context)
    {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        NetherForestVegetationConfig config = context.config();
        RandomSource random = context.random();
        if (!level.getBlockState(origin.below()).is(NATags.Blocks.WILD_PLANT_SOILS))
        {
            return false;
        }

        int y = origin.getY();
        if (y >= level.getMinBuildHeight() + 1 && y + 1 < level.getMaxBuildHeight())
        {
            int placed = 0;
            for (int i = 0; i < config.spreadWidth * config.spreadWidth; i++)
            {
                BlockPos finalPos = origin.offset(
                    random.nextInt(config.spreadWidth) - random.nextInt(config.spreadWidth),
                    random.nextInt(config.spreadHeight) - random.nextInt(config.spreadHeight),
                    random.nextInt(config.spreadWidth) - random.nextInt(config.spreadWidth)
                );
                BlockState state = config.stateProvider.getState(random, finalPos);
                if (level.isEmptyBlock(finalPos) && finalPos.getY() > level.getMinBuildHeight() && state.canSurvive(level, finalPos))
                {
                    level.setBlock(finalPos, state, 2);
                    placed++;
                }
            }
            return placed > 0;
        }

        return false;
    }
}
