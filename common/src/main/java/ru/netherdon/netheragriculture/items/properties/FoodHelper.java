package ru.netherdon.netheragriculture.items.properties;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class FoodHelper
{
    public static ItemStack returnContainer(ItemStack remaining, net.minecraft.world.entity.LivingEntity eater, Item container) {
        if (container == net.minecraft.world.item.Items.AIR ||
                eater instanceof net.minecraft.world.entity.player.Player player && player.getAbilities().instabuild) {
            return remaining;
        }
        ItemStack returned = new ItemStack(container);
        if (remaining.isEmpty()) return returned;
        if (eater instanceof net.minecraft.world.entity.player.Player player && !player.getInventory().add(returned)) {
            player.drop(returned, false);
        }
        return remaining;
    }

    public static void appendTooltip(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        FoodProperties food = stack.getFoodProperties(null);
        if (food != null)
        {
            appendTooltip(food, context, tooltipComponents, tooltipFlag);
        }
    }

    public static void appendTooltip(FoodProperties food, net.minecraft.world.level.Level context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        for (var effect : food.getEffects())
        {
            Component text = createEffectTooltip(effect.getFirst(), effect.getSecond(), context, tooltipFlag);
            tooltipComponents.add(text);
        }
    }

    public static Component createEffectTooltip(MobEffectInstance effectInstance, float probability, net.minecraft.world.level.Level context, TooltipFlag tooltipFlag)
    {
        MutableComponent prefix = Component.empty();
        if (probability != 1f)
        {
            prefix = Component.literal("*");
        }

        ChatFormatting formatting = effectInstance.getEffect().getCategory().getTooltipFormatting();

        MutableComponent name = Component.translatable(effectInstance.getDescriptionId());
        if (effectInstance.getAmplifier() > 0)
        {
            name = Component.translatable(
                "potion.withAmplifier", name, Component.translatable("potion.potency." + effectInstance.getAmplifier())
            );
        }

        if (!effectInstance.endsWithin(20))
        {
            name = Component.translatable(
                "potion.withDuration", name, MobEffectUtil.formatDuration(effectInstance, 1f)
            );
        }

        MutableComponent component = prefix.append(name).withStyle(formatting);
        if (tooltipFlag.isAdvanced())
        {
            int i = Math.round(probability * 100);
            MutableComponent probabilityText = Component.literal(" [" + i + "%]").withStyle(ChatFormatting.DARK_GRAY);
            component.append(probabilityText);
        }

        return component;
    }
}
