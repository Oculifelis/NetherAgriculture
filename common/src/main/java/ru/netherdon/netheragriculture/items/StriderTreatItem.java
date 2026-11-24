package ru.netherdon.netheragriculture.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import ru.netherdon.netheragriculture.items.properties.FoodHelper;
import ru.netherdon.netheragriculture.data.ItemProfile;
import ru.netherdon.netheragriculture.registries.NAItems;
import net.minecraft.core.HolderLookup;
import java.util.Optional;

import java.util.List;
import java.util.function.Consumer;

public class StriderTreatItem extends Item
{
    private static Optional<List<ItemProfile.Effect>> effects(HolderLookup.Provider registries, Item item)
    {
        if (registries == null) return item instanceof StriderTreatItem ? ItemProfile.bundled("strider_treat").striderEffects() : Optional.empty();
        var profile = ItemProfile.find(registries, item);
        if (profile.isPresent()) return profile.get().striderEffects();
        if (item instanceof StriderTreatItem && item != NAItems.STRIDER_TREAT.value())
            return ItemProfile.find(registries, NAItems.STRIDER_TREAT.value()).flatMap(ItemProfile::striderEffects);
        return Optional.empty();
    }

    public StriderTreatItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(itemStack, tooltipContext, display, tooltip, tooltipFlag);
        tooltip.accept(Component.translatable(this.getDescriptionId() + ".description").withStyle(ChatFormatting.GRAY));
        for (var effect : effects(tooltipContext.registries(), this).orElse(List.of()))
        {
            Component effectText = Component.literal(" ").append(
                FoodHelper.createEffectTooltip(effect.create(), effect.chance(), tooltipContext, tooltipFlag)
            );
            tooltip.accept(effectText);
        }
    }

    public void feedStrider(ItemStack stack, Level level, Strider strider, Player player)
    {
        effects(level.registryAccess(), stack.getItem()).ifPresent(effects -> feed(stack, level, strider, player, effects));
    }

    private static void feed(ItemStack stack, Level level, Strider strider, Player player, List<ItemProfile.Effect> effects)
    {
        if (!level.isClientSide())
        {
            for (var effect : effects)
            {
                if (effect.chance() >= 1 || level.getRandom().nextFloat() < effect.chance()) strider.addEffect(effect.create());
            }

            strider.setInLove(player);
            if (!strider.isSilent())
            {
                level.playSound((Player)null,
                    strider.getX(), strider.getY(), strider.getZ(),
                    SoundEvents.STRIDER_EAT, strider.getSoundSource(),
                    1.0F, 1.0F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F
                );
            }
        }

        stack.consume(1, player);
    }

    public static InteractionResult mobInteract(ItemStack stack, Level level, Entity entity, Player player)
    {
        if (entity instanceof Strider strider)
        {
            var effects = effects(level.registryAccess(), stack.getItem());
            if (effects.isEmpty()) return InteractionResult.PASS;
            if (stack.getItem() instanceof StriderTreatItem treat) treat.feedStrider(stack, level, strider, player);
            else feed(stack, level, strider, player, effects.get());
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
