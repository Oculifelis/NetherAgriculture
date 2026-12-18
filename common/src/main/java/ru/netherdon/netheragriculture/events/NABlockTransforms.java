package ru.netherdon.netheragriculture.events;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import ru.netherdon.netheragriculture.data.CropConversions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Hoe tilling of nylium and axe stripping of glowing stems, expressed as block transforms.
 * Tilling works on any face with no check of the block above, like the original tool hook.
 */
public final class NABlockTransforms
{
    private static volatile List<BlockTransformer.BlockTransformData> hoe = List.of();
    private static volatile List<BlockTransformer.BlockTransformData> axe = List.of();

    public static void reload()
    {
        // Farmland under a solid block would turn to netherrack at once.
        var roomAbove = BlockPredicate.not(BlockPredicate.hasSturdyFace(new Vec3i(0, 1, 0), Direction.DOWN));
        var tillRules = RuleBasedStateProvider.builder();
        CropConversions.FARMLANDS.forEach((from, to) -> tillRules.ifTrueThenProvide(
                BlockPredicate.allOf(BlockPredicate.matchesBlocks(from), roomAbove), to));
        hoe = CropConversions.FARMLANDS.isEmpty() ? List.of() : List.of(BlockTransformer.BlockTransformData.builder(tillRules.build())
            .sound(SoundEvents.HOE_TILL).disallowedFaces(List.of(Direction.DOWN)).build());

        var stripRules = RuleBasedStateProvider.builder();
        CropConversions.STRIPPED_LOGS.forEach((from, to) -> stripRules.ifTrueThenProvide(BlockPredicate.matchesBlocks(from), new CopyPropertiesProvider(to)));
        axe = CropConversions.STRIPPED_LOGS.isEmpty() ? List.of() : List.of(BlockTransformer.BlockTransformData.builder(stripRules.build())
            .sound(SoundEvents.AXE_STRIP).build());
    }

    private NABlockTransforms()
    {
    }

    public static List<BlockTransformer.BlockTransformData> withModTransforms(Holder<BlockTransformer> transformer, List<BlockTransformer.BlockTransformData> transforms)
    {
        List<BlockTransformer.BlockTransformData> extra;
        if (transformer == null)
        {
            return transforms;
        }
        else if (transformer.is(BlockTransformers.HOE))
        {
            extra = hoe;
        }
        else if (transformer.is(BlockTransformers.AXE))
        {
            extra = axe;
        }
        else
        {
            return transforms;
        }

        List<BlockTransformer.BlockTransformData> result = new ArrayList<>(extra.size() + transforms.size());
        result.addAll(extra);
        result.addAll(transforms);
        return result;
    }
}
