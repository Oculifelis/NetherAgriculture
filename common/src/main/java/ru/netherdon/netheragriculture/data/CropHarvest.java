package ru.netherdon.netheragriculture.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;
import ru.netherdon.netheragriculture.NetherAgriculture;

public final class CropHarvest {
    public static final ResourceKey<LootTable> CRIMSON = ResourceKey.create(Registries.LOOT_TABLE, NetherAgriculture.location("harvest/crimson_berry"));
    public static final ResourceKey<LootTable> WARPED = ResourceKey.create(Registries.LOOT_TABLE, NetherAgriculture.location("harvest/warped_berry"));

    public static void drop(ServerLevel level, BlockState state, BlockPos pos, Player player, ResourceKey<LootTable> key) {
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.INTERACTING_ENTITY, player).withParameter(LootContextParams.TOOL, player.getMainHandItem())
                .create(LootContextParamSets.BLOCK_INTERACT);
        for (var stack : level.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params, level.getRandom()))
            Block.popResource(level, pos, stack);
    }

    private CropHarvest() {}
}
