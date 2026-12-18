package ru.netherdon.netheragriculture.checks;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OverlayFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.block.state.BlockState;
import ru.netherdon.netheragriculture.blocks.DeadVinesBlock;
import ru.netherdon.netheragriculture.blocks.MortofructBlock;
import ru.netherdon.netheragriculture.events.EntityEventHandler.WarpTargetGoal;
import ru.netherdon.netheragriculture.registries.NABlocks;
import ru.netherdon.netheragriculture.registries.NAMobEffects;

final class WorldRuleChecks {
    static void run(ServerLevel level, BlockPos pos, boolean override, boolean fabric) {
        var soil = pos.below();
        for (var plant : List.of(NABlocks.CRIMSON_BERRY_SPROUTS.value(), NABlocks.NETHER_ROOTS.value(),
                NABlocks.TALL_WARPED_ROOTS.value(), NABlocks.WILD_LOTHUN.value(), NABlocks.WILD_SINFUL_EYES.value(),
                NABlocks.WILD_AZURE_MELON.value())) {
            level.setBlockAndUpdate(soil, Blocks.IRON_BLOCK.defaultBlockState());
            check(plant.defaultBlockState().canSurvive(level, pos) == override, "Wild plant on iron " + plant);
            if (!override) {
                level.setBlockAndUpdate(soil, Blocks.SOUL_SOIL.defaultBlockState());
                check(plant.defaultBlockState().canSurvive(level, pos), "Wild plant on soul soil " + plant);
            }
        }
        var vinePos = pos.above(3);
        var vine = NABlocks.DEAD_VINES.value();
        var shoot = vine.defaultBlockState().setValue(DeadVinesBlock.SHOOTS, true);
        level.setBlockAndUpdate(vinePos.above(), Blocks.NETHERRACK.defaultBlockState());
        level.setBlockAndUpdate(vinePos, shoot);
        vine.performBonemeal(level, level.getRandom(), vinePos, shoot, BonemealSource.INTERACTION);
        var fruit = level.getBlockState(vinePos.below());
        check(fruit.is(override ? Blocks.MELON : NABlocks.MORTOFRUCT.value()), "Vine fruit after bonemeal");
        check(override || fruit.getValue(MortofructBlock.WILD), "Wild hanging fruit");
        check(level.getBlockState(vinePos).getValue(DeadVinesBlock.ATTACHED), "Vine attaches to the chosen fruit");

        var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
        List<String> warped = modFeatures(biomes.getOrThrow(Biomes.WARPED_FOREST).value());
        List<String> crimson = modFeatures(biomes.getOrThrow(Biomes.CRIMSON_FOREST).value());
        List<String> wastes = modFeatures(biomes.getOrThrow(Biomes.NETHER_WASTES).value());
        var expectedWarped = new ArrayList<>(fabric
                ? List.of("azure_melon", "tall_warped_roots", "warped_berry_sprouts", "wild_lothun")
                : List.of("tall_warped_roots", "wild_lothun", "warped_berry_sprouts", "azure_melon"));
        if (override) expectedWarped.remove("azure_melon");
        check(warped.equals(expectedWarped), "Warped forest features " + warped);
        check(crimson.equals(fabric ? List.of("crimson_berry_sprouts", "mortofruct", "tall_crimson_roots", "wild_sinful_eyes")
                : List.of("tall_crimson_roots", "wild_sinful_eyes", "crimson_berry_sprouts", "mortofruct")), "Crimson forest features " + crimson);
        check(wastes.equals(override ? (fabric ? List.of("azure_melon", "nether_roots") : List.of("nether_roots", "azure_melon"))
                : List.of("nether_roots")), "Nether wastes features " + wastes);

        var features = level.registryAccess().lookupOrThrow(Registries.FEATURE);
        for (var key : List.of(NetherFeatures.CRIMSON_FOREST_VEGETATION, NetherFeatures.WARPED_FOREST_VEGETION)) {
            var feature = features.getOrThrow(key).value();
            var provider = (WeightedStateProvider)((SimpleBlockFeature)feature).toPlace().value();
            checkProvider(level, provider, override, 2, 13);
        }
        var providers = new ArrayList<WeightedStateProvider>();
        weightedProviders(features.getOrThrow(NetherFeatures.NYLIUM_BONEMEAL).value(), providers);
        check(providers.size() == 2, "Both native nylium branches");
        for (var provider : providers) checkProvider(level, provider, override, 4, 11);

        warpTarget(level, pos.offset(3, 10, 0), override);
    }

    private static List<String> modFeatures(net.minecraft.world.level.biome.Biome biome) {
        return biome.getGenerationSettings().features().get(GenerationStep.Decoration.VEGETAL_DECORATION.ordinal()).stream()
                .flatMap(holder -> holder.unwrapKey().stream()).map(key -> key.identifier())
                .filter(id -> id.getNamespace().equals("netheragriculture")).map(id -> id.getPath()).toList();
    }

    private static void weightedProviders(Feature feature, List<WeightedStateProvider> providers) {
        if (feature instanceof SimpleBlockFeature simple && simple.toPlace().value() instanceof WeightedStateProvider weighted)
            providers.add(weighted);
        if (feature instanceof OverlayFeature overlay)
            overlay.features().forEach(placed -> weightedProviders(placed.value().feature().value(), providers));
    }

    private static void checkProvider(ServerLevel level, WeightedStateProvider provider, boolean override, int normal, int changed) {
        Block expected = override ? Blocks.NETHER_WART_BLOCK : NABlocks.GLOWING_FUNGUS.value();
        Block excluded = override ? NABlocks.GLOWING_FUNGUS.value() : Blocks.NETHER_WART_BLOCK;
        WeightedList<BlockState> states = provider.weightedList();
        check(states.unwrap().stream().noneMatch(e -> e.value().is(excluded)), "Removed vegetation entry");
        int weight = states.unwrap().stream().filter(e -> e.value().is(expected)).mapToInt(e -> e.weight()).sum();
        check(weight == (override ? changed : normal), "Vegetation weight " + weight);
        var random = RandomSource.create(27161L);
        for (int i = 0; i < 4096; i++)
            if (provider.getState(level, random, BlockPos.ZERO).is(expected)) return;
        throw new AssertionError("Expected block never selected by native vegetation provider");
    }

    private static void warpTarget(ServerLevel level, BlockPos pos, boolean override) {
        var enderman = EntityTypes.ENDERMAN.create(level, EntitySpawnReason.COMMAND);
        var zombie = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
        var cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
        check(enderman != null && zombie != null && cow != null, "Warp hunter setup");
        Mob active = override ? zombie : enderman;
        Mob inactive = override ? enderman : zombie;
        active.snapTo(pos, 0, 0);
        inactive.snapTo(pos.east(2), 0, 0);
        cow.snapTo(pos.east(), 0, 0);
        check(level.addFreshEntity(active) && level.addFreshEntity(inactive) && level.addFreshEntity(cow), "Warp hunter spawn");
        try {
            var goal = warpGoal(active);
            var other = warpGoal(inactive);
            cow.addEffect(new MobEffectInstance(override ? NAMobEffects.WARP : MobEffects.GLOWING, 600));
            check(!canSelect(goal), "Unlisted effect");
            cow.removeAllEffects();
            cow.addEffect(new MobEffectInstance(override ? MobEffects.GLOWING : NAMobEffects.WARP, 600));
            check(!canSelect(other), "Unlisted hunter");
            check(canSelect(goal), "Listed hunter finds the marked cow");
            goal.start();
            check(active.getTarget() == cow, "Installed Warp goal acquires the marked cow");
            goal.stop();
        } finally {
            cow.discard();
            inactive.discard();
            active.discard();
        }
    }

    private static WarpTargetGoal warpGoal(Mob mob) {
        return mob.targetSelector.getAvailableGoals().stream().filter(wrapped -> wrapped.getPriority() == 3)
                .map(wrapped -> wrapped.getGoal()).filter(WarpTargetGoal.class::isInstance)
                .map(WarpTargetGoal.class::cast).findFirst().orElseThrow();
    }

    private static boolean canSelect(WarpTargetGoal goal) {
        for (int i = 0; i < 256; i++) if (goal.canUse()) return true;
        return false;
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
