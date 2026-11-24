package ru.netherdon.netheragriculture.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import ru.netherdon.netheragriculture.items.properties.FoodHelper;

import java.util.List;

public class BurningFoodItem extends BurningItem
{
    private final Item remainder;

    public BurningFoodItem(int fireTicks, Properties properties) {
        this(fireTicks, properties, Items.AIR);
    }

    public BurningFoodItem(int fireTicks, Properties properties, Item remainder) {
        super(fireTicks, properties);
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
