package ru.netherdon.netheragriculture.checks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.blocks.entities.BlackFurnaceBlockEntity;
import ru.netherdon.netheragriculture.forge.mixin.LootPoolAccess;
import ru.netherdon.netheragriculture.forge.mixin.WeightedStateAccess;
import ru.netherdon.netheragriculture.registries.*;

import java.util.HashMap;
import java.util.Map;

@net.minecraftforge.fml.common.Mod("netheragriculture_checks")
@GameTestHolder(NetherAgriculture.ID)
@PrefixGameTestTemplate(false)
public final class NetherSurvivalChecks
{
    private static final String ROOM = "survival_room";

    private static BlockHitResult top(BlockPos pos)
    {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
    }

    @GameTest(template = ROOM)
    public static void warpTargetsFollowPackTags(GameTestHelper h)
    {
        boolean override = Boolean.getBoolean("netheragriculture.warpOverride");
        var packs = java.util.List.copyOf(h.getLevel().getServer().getPackRepository().getSelectedIds());
        int overridePack = packs.indexOf("file/warp-target-override");
        h.assertTrue((overridePack >= 0) == override, "The Warp override pack is enabled only for the override run");
        h.assertTrue(!override || overridePack > packs.indexOf("mod_resources"), "The Warp override pack loads above mod data");
        var enderman = h.spawn(EntityType.ENDERMAN, new BlockPos(1, 1, 1));
        var zombie = h.spawn(EntityType.ZOMBIE, new BlockPos(3, 1, 1));
        var cow = h.spawn(EntityType.COW, new BlockPos(2, 1, 3));
        var warp = override ? net.minecraft.world.effect.MobEffects.GLOWING : NAMobEffects.WARP.value();
        cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(warp, 200));
        h.assertTrue(selectsWarpTarget(enderman, cow) == !override, "Endermen hunt only when the entity tag includes them");
        h.assertTrue(selectsWarpTarget(zombie, cow) == override, "The configured hunter follows the configured provoking effect");
        h.succeed();
    }

    private static boolean selectsWarpTarget(net.minecraft.world.entity.Mob mob, net.minecraft.world.entity.LivingEntity victim)
    {
        var goal = mob.targetSelector.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
                .filter(ru.netherdon.netheragriculture.events.EntityEventHandler.WarpTargetGoal.class::isInstance).findFirst().orElseThrow();
        mob.getRandom().setSeed(42L);
        for (int i = 0; i < 64; i++)
        {
            if (goal.canUse())
            {
                goal.start();
                return mob.getTarget() == victim;
            }
        }
        return false;
    }

    @GameTest(template = ROOM)
    public static void blazeFlightPreservesIndependentGrants(GameTestHelper h) {
        var level = h.getLevel();
        var player = new net.minecraft.server.level.ServerPlayer(level.getServer(), level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "FlightCheck"));
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
                new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), player);
        BlazeFlightChecks.run(player);
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void placementTillingAndSupport(GameTestHelper h)
    {
        var level = h.getLevel();
        var base = h.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        var above = base.above();
        var up = net.minecraft.core.Direction.UP;
        var player = h.makeMockSurvivalPlayer();
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.item.ItemStack> use = (pos, stack) -> {
            player.setItemInHand(hand, stack);
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, hand,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), up, pos, false)));
        };

        level.setBlock(base, stone, 3);
        level.setBlock(above, air, 3);
        level.setBlock(above.above(), stone, 3);
        use.accept(base, new net.minecraft.world.item.ItemStack(NAItems.GLOWING_TRAPDOOR.value()));
        h.assertTrue(level.getBlockState(above).is(NABlocks.GLOWING_TRAPDOOR.value()), "Trapdoor is placed");
        h.assertTrue(level.getBlockState(above.above()).is(stone.getBlock()), "Placing a trapdoor keeps the block above it");
        level.setBlock(above.above(), air, 3);
        level.setBlock(above, air, 3);

        level.setBlock(above, NABlocks.GLOWING_SPORES.value().defaultBlockState(), 3);
        var bottle = new net.minecraft.world.item.ItemStack(NAItems.GLOWING_SPORES_IN_A_BOTTLE.value());
        h.assertTrue(!level.getBlockState(above).canBeReplaced(new net.minecraft.world.item.context.BlockPlaceContext(player, hand, bottle,
            new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(above), up, above, false))), "Bottled spores do not replace a spore cloud");
        level.setBlock(above, air, 3);

        var nylium = net.minecraft.world.level.block.Blocks.CRIMSON_NYLIUM.defaultBlockState();
        level.setBlock(base, nylium, 3);
        level.setBlock(above, stone, 3);
        use.accept(base, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HOE));
        h.assertTrue(level.getBlockState(base).is(nylium.getBlock()), "Covered nylium is not tilled");
        level.setBlock(above, air, 3);
        use.accept(base, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HOE));
        h.assertTrue(level.getBlockState(base).is(NABlocks.CRIMSON_FARMLAND.value()), "Open nylium is tilled");

        level.setBlock(above, NABlocks.AZURE_MELON_CROP.value().defaultBlockState(), 3);
        h.assertTrue(level.getBlockState(above).is(NABlocks.AZURE_MELON_CROP.value()), "A grown melon stays on farmland");
        level.setBlock(base, air, 3);
        h.assertTrue(level.isEmptyBlock(above), "A grown melon breaks without support");

        level.setBlock(base, nylium, 3);
        level.setBlock(above, net.minecraft.world.level.block.Blocks.CRIMSON_ROOTS.defaultBlockState(), 3);
        level.setBlock(above.above(), stone, 3);
        var meal = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE_MEAL, 2);
        use.accept(above, meal);
        h.assertTrue(player.getMainHandItem().getCount() == 2, "Blocked roots do not use bone meal");
        level.setBlock(above.above(), air, 3);
        use.accept(above, meal);
        h.assertTrue(player.getMainHandItem().getCount() == 1 && level.getBlockState(above).is(NABlocks.TALL_CRIMSON_ROOTS.value()), "Open roots grow tall");
        player.setItemInHand(hand, net.minecraft.world.item.ItemStack.EMPTY);
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void tillAndGrowOnBothSoils(GameTestHelper h)
    {
        var level = h.getLevel();
        Player player = h.makeMockSurvivalPlayer();
        for (int x = 1; x <= 2; x++)
        {
            boolean crimson = x == 1;
            var soil = crimson ? NABlocks.CRIMSON_FARMLAND.value() : NABlocks.WARPED_FARMLAND.value();
            var seeds = crimson ? NAItems.CRIMSON_BERRY_SEEDS.value() : NAItems.WARPED_BERRY_SEEDS.value();
            var crop = crimson ? NABlocks.CRIMSON_BERRY_ROOTS.value() : NABlocks.WARPED_BERRY_ROOTS.value();
            BlockPos pos = h.absolutePos(new BlockPos(x, 1, 1));
            level.setBlockAndUpdate(pos, (crimson ? Blocks.CRIMSON_NYLIUM : Blocks.WARPED_NYLIUM).defaultBlockState());
            player.setItemInHand(InteractionHand.MAIN_HAND, Items.IRON_HOE.getDefaultInstance());
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, top(pos)));
            h.assertTrue(level.getBlockState(pos).is(soil), "Hoe did not till the nylium");
            player.setItemInHand(InteractionHand.MAIN_HAND, seeds.getDefaultInstance());
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, top(pos)));
            h.assertTrue(level.getBlockState(pos.above()).is(crop), "Survival seeds did not plant");
            ItemStack meal = new ItemStack(Items.BONE_MEAL, 2);
            h.assertTrue(BoneMealItem.applyBonemeal(meal, level, pos.above(), player), "Crop rejected bone meal");
            h.assertTrue(meal.getCount() == 1 && crop.getAge(level.getBlockState(pos.above())) > 0, "Crop failed to grow once");
        }
        BlockPos invalid = h.absolutePos(new BlockPos(3, 1, 1));
        level.setBlockAndUpdate(invalid, Blocks.FARMLAND.defaultBlockState());
        h.assertFalse(NABlocks.CRIMSON_BERRY_ROOTS.value().defaultBlockState().canSurvive(level, invalid.above()), "Overworld farmland accepted Nether seeds");
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void tallRootsUseOneBoneMeal(GameTestHelper h)
    {
        BlockPos pos = h.absolutePos(new BlockPos(1, 2, 1));
        var level = h.getLevel();
        level.setBlockAndUpdate(pos.below(), Blocks.CRIMSON_NYLIUM.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.CRIMSON_ROOTS.defaultBlockState());
        ItemStack stack = new ItemStack(Items.BONE_MEAL, 2);
        h.assertTrue(BoneMealItem.applyBonemeal(stack, level, pos, h.makeMockSurvivalPlayer()), "Roots rejected bone meal");
        h.assertTrue(stack.getCount() == 1, "Growing double roots must consume exactly one bone meal");
        h.assertTrue(level.getBlockState(pos).is(NABlocks.TALL_CRIMSON_ROOTS.value())
            && level.getBlockState(pos.above()).getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER, "Missing tall roots");
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void harvestAndPlaceSpores(GameTestHelper h)
    {
        var level = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        var spores = NABlocks.GLOWING_SPORES.value().defaultBlockState();
        level.setBlockAndUpdate(pos, spores);
        level.setBlockAndUpdate(pos.below(), Blocks.NETHERRACK.defaultBlockState());
        Player player = h.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, Items.STICK.getDefaultInstance());
        h.assertFalse(spores.use(level, player, InteractionHand.MAIN_HAND, top(pos)).consumesAction(), "A stick collected spores");
        player.setItemInHand(InteractionHand.OFF_HAND, Items.GLASS_BOTTLE.getDefaultInstance());
        h.assertTrue(spores.use(level, player, InteractionHand.OFF_HAND, top(pos)).consumesAction(), "Empty bottle could not collect spores");
        h.assertTrue(level.isEmptyBlock(pos) && player.getOffhandItem().is(NAItems.GLOWING_SPORES_IN_A_BOTTLE.value()), "Filled bottle missing");
        player.getOffhandItem().useOn(new UseOnContext(player, InteractionHand.OFF_HAND, top(pos.below())));
        h.assertTrue(level.getBlockState(pos).is(spores.getBlock()) && player.getOffhandItem().is(Items.GLASS_BOTTLE), "Placing spores lost the bottle");
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void foodReturnsBowlsSticksAndBottles(GameTestHelper h)
    {
        Player player = h.makeMockSurvivalPlayer();
        for (var pair : Map.of(NAItems.BLAZE_CREAM_SOUP.value(), Items.BOWL, NAItems.NETHER_BARBECUE_ON_A_STICK.value(), Items.STICK,
                NAItems.CRIMSON_BERRY_JAM.value(), Items.GLASS_BOTTLE).entrySet())
        {
            Item food = pair.getKey(), remainder = pair.getValue();
            ItemStack single = food.finishUsingItem(new ItemStack(food), h.getLevel(), player);
            h.assertTrue(single.is(remainder) && single.getCount() == 1, "Missing single food container for " + food);
            int before = player.getInventory().countItem(remainder);
            ItemStack stacked = food.finishUsingItem(new ItemStack(food, 2), h.getLevel(), player);
            h.assertTrue(stacked.is(food) && stacked.getCount() == 1 && player.getInventory().countItem(remainder) == before + 1,
                "Stacked food returned the wrong container for " + food);
        }
        h.succeed();
    }

    @GameTest(template = ROOM, timeoutTicks = 260)
    public static void blackFurnaceCooksWithBlazeFruit(GameTestHelper h)
    {
        var furnace = NABlocks.BLACK_FURNACE.value();
        BlockPos pos = new BlockPos(2, 2, 2);
        h.setBlock(pos, furnace);
        var oven = (BlackFurnaceBlockEntity) h.getBlockEntity(pos);
        h.assertTrue(ForgeHooks.getBurnTime(NAItems.BLAZE_FRUIT.value().getDefaultInstance(), NARecipeTypes.NETHER_COOKING.value()) == 2000,
            "Blaze fruit must burn for 2000 ticks");
        h.assertTrue(Math.abs(ComposterBlock.COMPOSTABLES.getFloat(NAItems.BLAZE_FRUIT.value()) - 0.7F) < 0.0001F, "Blaze fruit compost chance changed");
        oven.setItem(0, NAItems.HOGLIN_MEAT.value().getDefaultInstance());
        oven.setItem(1, NAItems.BLAZE_FRUIT.value().getDefaultInstance());
        h.succeedWhen(() -> {
            h.assertTrue(oven.getItem(2).is(NAItems.COOKED_HOGLIN_MEAT.value()), "Black furnace has not cooked the hoglin meat");
            h.assertTrue(oven.getItem(0).isEmpty() && oven.getItem(1).isEmpty(), "Furnace did not consume the ingredient and fuel");
        });
    }

    @GameTest(template = ROOM)
    public static void crateKeepsItsContainer(GameTestHelper h)
    {
        var level = h.getLevel();
        var grid = new TransientCraftingContainer(new CraftingMenu(1, h.makeMockSurvivalPlayer().getInventory()), 2, 2);
        grid.setItem(2, new ItemStack(NABlocks.CRIMSON_CRATE_OF_BLAZE_FRUIT.value()));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var fruit = recipe.assemble(grid, level.registryAccess());
        h.assertTrue(fruit.is(NAItems.BLAZE_FRUIT.value()) && fruit.getCount() == 8, "Crate did not return eight fruit");
        h.assertTrue(recipe.getRemainingItems(grid).get(2).is(NABlocks.CRIMSON_CRATE.value().asItem()), "Crate did not return the empty container");
        grid.setItem(1, Items.STICK.getDefaultInstance());
        h.assertFalse(recipe.matches(grid, level), "Extra ingredients must prevent emptying a crate");
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void brewingKeepsTheBottleType(GameTestHelper h)
    {
        for (Item container : new Item[] {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION})
        {
            ItemStack warp = PotionBrewing.mix(NAItems.WARPED_BERRY.value().getDefaultInstance(), PotionUtils.setPotion(new ItemStack(container), Potions.AWKWARD));
            ItemStack flight = PotionBrewing.mix(NAItems.BLAZING_GOLDEN_LOTHUN.value().getDefaultInstance(), PotionUtils.setPotion(new ItemStack(container), Potions.SLOW_FALLING));
            h.assertTrue(warp.is(container) && PotionUtils.getPotion(warp) == NAPotions.WARP.value(), "Warp potion failed for " + container);
            h.assertTrue(flight.is(container) && PotionUtils.getPotion(flight) == NAPotions.BLAZE_FLIGHT.value(), "Blaze flight potion failed for " + container);
        }
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void striderTreatSurvivesReload(GameTestHelper h)
    {
        var level = h.getLevel();
        var strider = h.spawn(EntityType.STRIDER, 2, 2, 2);
        Player player = h.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NAItems.STRIDER_TREAT.value(), 2));
        h.assertTrue(player.interactOn(strider, InteractionHand.MAIN_HAND).consumesAction(), "Strider interaction failed");
        h.assertTrue(player.getMainHandItem().getCount() == 1 && strider.hasEffect(NAMobEffects.LONG_LEGS.value()), "Treat or its effects missing");
        CompoundTag saved = new CompoundTag();
        strider.saveWithoutId(saved);
        var restored = EntityType.STRIDER.create(level);
        restored.load(saved);
        restored.setSuffocating(true);
        restored.tick();
        h.assertTrue(restored.hasEffect(NAMobEffects.INTERNAL_HEAT.value()) && !restored.isSuffocating(), "Strider lost its warmth after save and load");
        restored.removeEffect(NAMobEffects.INTERNAL_HEAT.value());
        restored.tick();
        h.assertTrue(restored.isSuffocating(), "Strider stayed warm after the effect was removed");
        h.succeed();
    }

    @GameTest(template = ROOM)
    public static void barteringLootAndVegetationAreLive(GameTestHelper h)
    {
        var level = h.getLevel();
        var piglin = h.spawn(EntityType.PIGLIN, 2, 2, 2);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, piglin).create(LootContextParamSets.PIGLIN_BARTER);
        var context = new LootContext.Builder(params).create(null);
        var pool = level.getServer().getLootData().getLootTable(LootTableNames.PIGLIN_BARTERING).getPool("main");
        Map<Item, Integer> weights = new HashMap<>();
        for (var entry : ((LootPoolAccess) pool).netheragriculture$getEntries())
            entry.expand(context, choice -> choice.createItemStack(stack -> weights.put(stack.getItem(), choice.getWeight(0)), context));
        h.assertTrue(weights.containsKey(Items.ENDER_PEARL) && weights.getOrDefault(NAItems.CRIMSON_BERRY_SEEDS.value(), 0) == 40
            && weights.getOrDefault(NAItems.DEAD_VINES.value(), 0) == 35, "Piglin trade pool lost vanilla or Nether drops");

        var strider = h.spawn(EntityType.STRIDER, 3, 2, 3);
        var drops = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, strider)
            .withParameter(LootContextParams.ORIGIN, strider.position()).withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
            .create(LootContextParamSets.ENTITY);
        var items = level.getServer().getLootData().getLootTable(LootTableNames.STRIDER).getRandomItems(drops);
        h.assertTrue(items.stream().anyMatch(stack -> stack.is(NAItems.STRIDER_LEG.value())), "Strider loot modifier did not add its table");
        var features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        for (var entry : Map.of(NetherFeatures.CRIMSON_FOREST_VEGETATION, 2, NetherFeatures.WARPED_FOREST_VEGETION, 2,
                NetherFeatures.CRIMSON_FOREST_VEGETATION_BONEMEAL, 4, NetherFeatures.WARPED_FOREST_VEGETATION_BONEMEAL, 4).entrySet())
        {
            var config = (NetherForestVegetationConfig) features.getOrThrow(entry.getKey()).config();
            var states = ((WeightedStateAccess) config.stateProvider).netheragriculture$getStates().unwrap();
            h.assertTrue(states.stream().anyMatch(row -> row.getData().is(NABlocks.GLOWING_FUNGUS.value()) && row.getWeight().asInt() == entry.getValue()),
                "Wrong glowing fungus weight at " + entry.getKey().location());
        }
        h.succeed();
    }
}
