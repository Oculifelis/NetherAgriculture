package ru.netherdon.netheragriculture.checks;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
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
    public static void run(MinecraftServer server) {
        String mode = System.getProperty("netheragriculture.ruleTest");
        if (mode == null) return;
        boolean override = mode.equals("override");
        if (!override && !mode.equals("defaults")) throw new IllegalArgumentException(mode);
        try {
            var level = server.overworld();
            var player = new ServerPlayer(server, level, new GameProfile(new UUID(0, 96), "CropCheck"), ClientInformation.createDefault());
            var pos = new BlockPos(8, 106, 8);
            var strider = EntityTypes.STRIDER.create(level, EntitySpawnReason.COMMAND);
            require(strider != null, "Strider creation");
            foodAndTreats(level, player, strider, override);
            toolsAndSpores(level, player, pos, override);
            var compost = Blocks.COMPOSTER.defaultBlockState();
            level.setBlockAndUpdate(pos, compost);
            var result = ComposterBlock.insertItem(strider, compost, level, new ItemStack(NAItems.CRIMSON_BERRY), pos);
            require(result.getValue(ComposterBlock.LEVEL) == (override ? 0 : 1), "Berry composting");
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
        level.setBlockAndUpdate(pos.below(), Blocks.CRIMSON_NYLIUM.defaultBlockState());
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
