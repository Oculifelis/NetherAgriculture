package ru.netherdon.netheragriculture.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.netherdon.netheragriculture.client.particles.options.GlowingSporeAirParticleOptions;

import java.util.List;
import java.util.LinkedHashSet;
import net.minecraft.tags.TagKey;
import ru.netherdon.netheragriculture.NetherAgriculture;

public class GlowingSporesBlock extends Block
{
    public static final MapCodec<GlowingSporesBlock> CODEC = RecordCodecBuilder.mapCodec((instance) ->
        instance.group(
            ResourceKey.codec(Registries.ITEM).fieldOf("container").forGetter((block) -> block.containerKey),
            propertiesCodec()
        ).apply(instance, GlowingSporesBlock::new)
    );

    private static final TagKey<Item> CONTAINERS = TagKey.create(Registries.ITEM, NetherAgriculture.location("spore_containers"));
    private static final TagKey<Item> INSPECTION_ITEMS = TagKey.create(Registries.ITEM, NetherAgriculture.location("spore_inspection_items"));
    private final ResourceKey<Item> containerKey;
    private Item container;

    public GlowingSporesBlock(ResourceKey<Item> container, Properties properties)
    {
        super(properties);
        this.containerKey = container;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult)
    {
        if (isContainer(itemStack))
        {
            level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 11);
            ItemStack glowingSporesStack = new ItemStack(this.asItem());
            player.setItemInHand(interactionHand, ItemUtils.createFilledResult(itemStack, player, glowingSporesStack));
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource)
    {
        if (randomSource.nextInt(7) != 0)
        {
            return;
        }

        double sporePosX = blockPos.getX() + randomSource.nextDouble();
        double sporePosY = blockPos.getY() + randomSource.nextDouble();
        double sporePosZ = blockPos.getZ() + randomSource.nextDouble();
        var particleOptions = new GlowingSporeAirParticleOptions(blockState.getBlock(), blockPos.immutable());
        level.addParticle(particleOptions, sporePosX, sporePosY, sporePosZ, 0d, 0d, 0d);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context)
    {
        return !context.getItemInHand().is(this.asItem()) && super.canBeReplaced(state, context);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        // Shapes are cached before tags load, so only check a real holder here.
        if (context instanceof EntityCollisionContext entityContext
            && entityContext.getEntity() instanceof LivingEntity living
            && this.canBeInspectedBy(living))
        {
            return super.getShape(state, level, pos, context);
        }

        return Shapes.empty();
    }

    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos blockPos, BlockState blockState) {}

    @Override
    protected RenderShape getRenderShape(BlockState blockState)
    {
        return RenderShape.INVISIBLE;
    }

    public List<Item> getInteractableItems()
    {
        var items = new LinkedHashSet<Item>();
        for (var tag : List.of(INSPECTION_ITEMS, CONTAINERS))
            BuiltInRegistries.ITEM.get(tag).ifPresent(holders -> holders.forEach(holder -> items.add(holder.value())));
        if (getContainer() != Items.GLASS_BOTTLE) items.add(getContainer());
        return List.copyOf(items);
    }

    @Override
    protected MapCodec<? extends GlowingSporesBlock> codec()
    {
        return CODEC;
    }

    protected Item getContainer()
    {
        if (this.container == null)
        {
            this.container = BuiltInRegistries.ITEM.getOrThrow(this.containerKey).value();
        }

        return this.container;
    }

    private boolean isContainer(ItemStack stack)
    {
        return stack.is(CONTAINERS) || (getContainer() != Items.GLASS_BOTTLE && stack.is(getContainer()));
    }

    public boolean canInteractWith(ItemStack stack)
    {
        return stack.is(INSPECTION_ITEMS) || isContainer(stack);
    }

    public boolean canBeInspectedBy(@org.jetbrains.annotations.Nullable LivingEntity entity)
    {
        return entity != null && (this.canInteractWith(entity.getMainHandItem()) || this.canInteractWith(entity.getOffhandItem()));
    }
}
