package ru.netherdon.netheragriculture.checks;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import ru.netherdon.netheragriculture.registries.NAPotions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.netherdon.netheragriculture.items.StriderTreatItem;
import ru.netherdon.netheragriculture.registries.NABlocks;
import ru.netherdon.netheragriculture.registries.NAItems;
import ru.netherdon.netheragriculture.registries.NAMobEffects;

public final class RuleChecks {
    public static void run(MinecraftServer server, boolean fabric) {
        String mode = System.getProperty("netheragriculture.ruleTest");
        if (mode == null) return;
        boolean override = mode.equals("override");
        if (!override && !mode.equals("defaults")) throw new IllegalArgumentException(mode);
        try {
            var level = server.overworld();
            var player = new ServerPlayer(server, level, new GameProfile(new UUID(0, 96), "CropCheck"), ClientInformation.createDefault());
            if (fabric) {
                var flightPlayer = new ServerPlayer(server, level, new GameProfile(new UUID(0, 97), "FlightCheck"),
                        ClientInformation.createDefault());
                new net.minecraft.server.network.ServerGamePacketListenerImpl(server,
                        new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), flightPlayer,
                        net.minecraft.server.network.CommonListenerCookie.createInitial(flightPlayer.getGameProfile(), false));
                BlazeFlightChecks.run(flightPlayer);
            }
            var pos = new BlockPos(8, 106, 8);
            // No spawn chunks any more: force the test chunk and wait until its entities are visible, or drops go unseen.
            level.setChunkForced(0, 0, true);
            for (int i = 0; i < 20000 && !level.isPositionEntityTicking(pos); i++) {
                if (!level.getChunkSource().pollTask()) java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);
            }
            require(level.isPositionEntityTicking(pos), "Test chunk loaded");
            var strider = EntityTypes.STRIDER.create(level, EntitySpawnReason.COMMAND);
            require(strider != null, "Strider creation");
            foodAndTreats(level, player, strider, override);
            toolsAndSpores(level, player, pos, override);
            var compost = Blocks.COMPOSTER.defaultBlockState();
            level.setBlockAndUpdate(pos, compost);
            var result = ComposterBlock.insertItem(strider, compost, level, new ItemStack(NAItems.CRIMSON_BERRY), pos);
            require(result.getValue(ComposterBlock.LEVEL) == (override ? 0 : 1), "Berry composting");
            checkLoot(level, player, pos.above(5), override, fabric);
            checkBrewing(server, override);
            WorldRuleChecks.run(level, pos.above(10), override, fabric);
            BeeChecks.run(level, pos.above(20));
            Files.writeString(Path.of("agriculture-rules.passed"), mode);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } finally {
            server.halt(false);
        }
    }

    private static void foodAndTreats(ServerLevel level, ServerPlayer player, Strider strider, boolean override) {
        var fruit = new ItemStack(NAItems.BLAZING_GOLDEN_LOTHUN);
        var food = fruit.get(DataComponents.FOOD);
        var use = fruit.get(DataComponents.CONSUMABLE);
        require(food.nutrition() == (override ? 3 : 7) && food.canAlwaysEat() == !override
                && Math.abs(food.saturation() - (override ? 1.5f : 9.8f)) < .00001f, "Lothun food values");
        require(use.consumeSeconds() == (override ? .6f : 1.6f), "Lothun consumption time");
        NAItems.BLAZING_GOLDEN_LOTHUN.value().inventoryTick(fruit, level, player, EquipmentSlot.MAINHAND);
        require(player.getRemainingFireTicks() == (override ? 7 : 60), "Held fruit burn time");
        fruit.finishUsingItem(level, strider);
        require(strider.hasEffect(MobEffects.GLOWING) == override && strider.hasEffect(MobEffects.FIRE_RESISTANCE) == !override,
                "Consumed fruit effects");
        strider.removeAllEffects();
        strider.setSilent(true);
        var treat = new ItemStack(NAItems.STRIDER_TREAT.value());
        require(StriderTreatItem.mobInteract(treat, level, strider, player).consumesAction() && treat.isEmpty(), "Feeding a Strider");
        require(strider.isInLove() && strider.hasEffect(MobEffects.LUCK) == override
                && strider.hasEffect(NAMobEffects.INTERNAL_HEAT) == !override, "Strider treat behavior");
        if (override) require(strider.getEffect(MobEffects.LUCK).getDuration() == 93 && strider.getEffect(MobEffects.LUCK).getAmplifier() == 1, "Treat duration and level");
        else require(strider.getEffect(NAMobEffects.INTERNAL_HEAT).getDuration() == 6000
                && strider.hasEffect(NAMobEffects.LONG_LEGS) && strider.hasEffect(MobEffects.SPEED)
                && strider.hasEffect(MobEffects.RESISTANCE), "Original four treat effects");
        var jam = new ItemStack(NAItems.CRIMSON_BERRY_JAM);
        require(jam.finishUsingItem(level, strider).is(override ? Items.BOWL : Items.GLASS_BOTTLE), "Jam container");
    }

    private static void toolsAndSpores(ServerLevel level, ServerPlayer player, BlockPos pos, boolean override) {
        level.setBlockAndUpdate(pos, Blocks.CRIMSON_NYLIUM.defaultBlockState());
        use(player, pos, Items.IRON_HOE);
        require(level.getBlockState(pos).is(override ? NABlocks.WARPED_FARMLAND.value() : NABlocks.CRIMSON_FARMLAND.value()), "Hoe tilling");
        // The override pack swaps wild plant soils for iron blocks, so the tall roots need that to survive.
        level.setBlockAndUpdate(pos.below(), (override ? Blocks.IRON_BLOCK : Blocks.CRIMSON_NYLIUM).defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.CRIMSON_ROOTS.defaultBlockState());
        use(player, pos, Items.BONE_MEAL);
        require(level.getBlockState(pos).is(override ? NABlocks.TALL_WARPED_ROOTS.value() : NABlocks.TALL_CRIMSON_ROOTS.value())
                && level.getBlockState(pos.above()).is(level.getBlockState(pos).getBlock()), "Bonemeal grows both halves");
        level.setBlockAndUpdate(pos, NABlocks.GLOWING_STEM.value().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        use(player, pos, Items.IRON_AXE);
        require(level.getBlockState(pos).is(override ? NABlocks.STRIPPED_GLOWING_HYPHAE.value() : NABlocks.STRIPPED_GLOWING_STEM.value())
                && level.getBlockState(pos).getValue(RotatedPillarBlock.AXIS) == Direction.Axis.X, "Glowing stem stripping");
        var spores = NABlocks.GLOWING_SPORES.value();
        require(spores.canInteractWith(new ItemStack(Items.STICK)) == override
                && spores.canInteractWith(new ItemStack(NAItems.GLOWING_SPORES_IN_A_BOTTLE.value())) == !override, "Visible spore tools");
        level.setBlockAndUpdate(pos, spores.defaultBlockState());
        var hit = hit(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(override ? Items.GLASS_BOTTLE : Items.BOWL));
        level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        require(level.getBlockState(pos).is(spores), "Unlisted spore container");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(override ? Items.BOWL : Items.GLASS_BOTTLE));
        level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        require(level.isEmptyBlock(pos) && player.getMainHandItem().is(NAItems.GLOWING_SPORES_IN_A_BOTTLE.value()), "Spore collection");
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(pos.below())));
        require(level.getBlockState(pos).is(spores) && player.getMainHandItem().is(override ? Items.BOWL : Items.GLASS_BOTTLE), "Spore placement container");
    }

    private static void checkLoot(ServerLevel level, ServerPlayer player, BlockPos pos, boolean override, boolean fabric) {
        int offset = 0;
        for (var crop : List.of(NABlocks.CRIMSON_BERRY_ROOTS.value(), NABlocks.WARPED_BERRY_ROOTS.value())) {
            var at = pos.offset(offset++ * 4, 0, 0);
            boolean crimson = crop == NABlocks.CRIMSON_BERRY_ROOTS.value();
            level.setBlockAndUpdate(at.below(), (crimson ? NABlocks.CRIMSON_FARMLAND : NABlocks.WARPED_FARMLAND).value().defaultBlockState());
            level.setBlockAndUpdate(at, crop.getStateForAge(crop.getMaxAge()));
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            require(level.getBlockState(at).useWithoutItem(level, player, hit(at)).consumesAction(), "Picking ripe berries");
            var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(1));
            require(drops.size() == 1 && crop.getAge(level.getBlockState(at)) == crop.getMaxAge() - 1, "Berry drop and regrowth: " + drops.size() + " drops " + drops.stream().map(e -> e.getItem().toString()).toList() + ", age " + crop.getAge(level.getBlockState(at)) + " block " + level.getBlockState(at));
            var stack = drops.get(0).getItem();
            Item expected = override ? (crimson ? Items.DIAMOND : Items.EMERALD) : (crimson ? NAItems.CRIMSON_BERRY : NAItems.WARPED_BERRY).value();
            require(stack.is(expected) && (override ? stack.getCount() == 3 : stack.getCount() >= 1 && stack.getCount() <= 2), "Harvest table");
            drops.get(0).discard();
        }

        var piglin = EntityTypes.PIGLIN.create(level, EntitySpawnReason.COMMAND);
        var barter = loot(level, "gameplay/piglin_bartering");
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, piglin).create(LootContextParamSets.PIGLIN_BARTER);
        var originals = List.of(NAItems.CRIMSON_BERRY_SEEDS.value(), NAItems.CRIMSON_BERRY.value(), NAItems.SINFUL_EYES.value(),
                NAItems.MORTOFRUCT_HALF.value(), NAItems.DEAD_VINES.value());
        var found = new HashSet<Item>();
        boolean emerald = false;
        for (int i = 1; i <= 800; i++) {
            for (var stack : barter.getRandomItems(params, (long) i * 1013904223)) {
                if (originals.contains(stack.getItem())) {
                    int index = originals.indexOf(stack.getItem());
                    require(stack.getCount() >= List.of(3, 3, 3, 2, 1).get(index)
                            && stack.getCount() <= List.of(8, 10, 8, 9, 5).get(index), "Barter quantity");
                    found.add(stack.getItem());
                }
                if (stack.is(Items.EMERALD_BLOCK)) {
                    require(stack.getCount() == 4, "Replacement barter count");
                    emerald = true;
                }
            }
        }
        require((override ? found.isEmpty() : found.size() == 5) && emerald == override, "Piglin barter table");

        if (fabric) {
            var chest = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.CHEST);
            var fortress = loot(level, "chests/nether_bridge").getRandomItems(chest, 29L);
            require(fortress.stream().anyMatch(stack -> stack.is(Items.EMERALD_BLOCK)) == override, "Fortress extra pool");
            var hoglin = EntityTypes.HOGLIN.create(level, EntitySpawnReason.COMMAND);
            var mob = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, hoglin)
                    .withParameter(LootContextParams.ORIGIN, hoglin.position()).withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .create(LootContextParamSets.ENTITY);
            var table = loot(level, "entities/hoglin");
            boolean hasMeat = false;
            boolean hasShard = false;
            for (int i = 1; i <= 64; i++) for (var stack : table.getRandomItems(mob, (long) i * 1664525)) {
                hasMeat |= stack.is(NAItems.HOGLIN_MEAT);
                hasShard |= stack.is(Items.AMETHYST_SHARD);
            }
            require(hasMeat == !override && hasShard == override, "Hoglin replacement item");
        }
    }

    private static LootTable loot(ServerLevel level, String name) {
        return level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(name)));
    }

    private static void checkBrewing(MinecraftServer server, boolean override) {
        for (Item container : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            require(isPotion(brew(server, container, Potions.SLOW_FALLING, NAItems.BLAZING_GOLDEN_LOTHUN.value()), container, NAPotions.BLAZE_FLIGHT), "Blaze flight brewing");
            var warp = brew(server, container, Potions.AWKWARD, NAItems.WARPED_BERRY.value());
            require(override ? warp.isEmpty() : isPotion(warp, container, NAPotions.WARP), "Warp brewing");
        }
    }

    private static boolean isPotion(ItemStack stack, Item container, Holder<Potion> potion) {
        return stack.is(container) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(potion::equals).isPresent();
    }

    private static ItemStack brew(MinecraftServer server, Item container, Holder<Potion> potion, Item ingredient) {
        var input = PotionContents.createItemStack(container, potion);
        var added = new ItemStack(ingredient);
        var pair = new BrewingInput(input, added);
        return server.getRecipeManager().getRecipeFor(RecipeType.BREWING, pair, server.overworld())
                .map(hit -> hit.value().assemble(pair)).orElse(ItemStack.EMPTY);
    }

    private static void use(ServerPlayer player, BlockPos pos, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(pos)));
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    private static void require(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
    }

    private RuleChecks() {}
}
