package ru.netherdon.netheragriculture.items;

import ru.netherdon.netheragriculture.data.ItemProfile;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

// 1.21.1 overrode getDescriptionId to use the item key; 26.x Item.Properties defaults to the item key
public class GlowingSporesInBottleItem extends BlockItem
{
    private final Item container;

    public GlowingSporesInBottleItem(Block block, Item container, Properties properties)
    {
        super(block, properties);
        this.container = container;
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        InteractionResult interactionResult = super.useOn(context);
        Player player = context.getPlayer();
        if (interactionResult.consumesAction() && player != null && !player.hasInfiniteMaterials())
        {
            ItemStack emptyStack = new ItemStack(ItemProfile.find(context.getLevel().registryAccess(), this)
                .flatMap(ItemProfile::container).map(ItemProfile::item).orElse(this.container));
            if (player.getItemInHand(context.getHand()).isEmpty())
            {
                player.setItemInHand(context.getHand(), emptyStack);
            }
            else if (!player.getInventory().add(emptyStack))
            {
                player.drop(emptyStack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
        }

        return interactionResult;
    }

}
