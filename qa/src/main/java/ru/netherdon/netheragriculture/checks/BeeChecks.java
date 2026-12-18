package ru.netherdon.netheragriculture.checks;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.netherdon.netheragriculture.registries.NABlocks;
import ru.netherdon.netheragriculture.registries.NATags;

// Bees must never grow Nether crops, on either loader. Wheat is the control that proves the goal really runs.
final class BeeChecks {
    static void run(ServerLevel level, BlockPos pos) {
        var bee = EntityTypes.BEE.create(level, EntitySpawnReason.COMMAND);
        if (bee == null) throw new AssertionError("Bee creation");
        bee.setPos(pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5);
        Goal goal;
        try {
            var ctor = Class.forName("net.minecraft.world.entity.animal.bee.Bee$BeeGrowCropGoal").getDeclaredConstructor(Bee.class);
            ctor.setAccessible(true);
            goal = (Goal) ctor.newInstance(bee);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        var wheat = Blocks.WHEAT.defaultBlockState();
        if (grow(level, pos, goal, Blocks.FARMLAND, wheat) == wheat) throw new AssertionError("Bees grow wheat");
        List<Block> crops = BuiltInRegistries.BLOCK.stream().filter(b -> b.defaultBlockState().is(NATags.Blocks.NETHER_CROPS)).toList();
        if (!crops.contains(NABlocks.CRIMSON_BERRY_ROOTS.value())) throw new AssertionError("Nether crops tag");
        for (var crop : crops) {
            var state = crop.defaultBlockState();
            var after = grow(level, pos, goal, NABlocks.CRIMSON_FARMLAND.value(), state);
            if (after != state) throw new AssertionError("Bees grew " + BuiltInRegistries.BLOCK.getKey(crop) + " to " + after);
        }
    }

    private static BlockState grow(ServerLevel level, BlockPos pos, Goal goal, Block soil, BlockState crop) {
        level.setBlockAndUpdate(pos.below(), soil.defaultBlockState());
        level.setBlockAndUpdate(pos, crop);
        // The goal rolls 1 in 15 per tick, so 600 ticks always reach a growth step.
        for (int i = 0; i < 600; i++) goal.tick();
        var after = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        return after;
    }

    private BeeChecks() {}
}
