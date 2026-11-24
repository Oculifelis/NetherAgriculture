package ru.netherdon.netheragriculture.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import ru.netherdon.netheragriculture.items.properties.FoodHelper;

import java.util.List;

public class FoodItem extends Item
{

    private final Item remainder;

    public FoodItem(Properties properties) {
        this(properties, Items.AIR);
    }

    public FoodItem(Properties properties, Item remainder) {
        super(properties);
        this.remainder = remainder;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        return FoodHelper.returnContainer(super.finishUsingItem(stack, level, eater), eater, remainder);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        FoodHelper.appendTooltip(stack, context, tooltipComponents, tooltipFlag);
    }
}
