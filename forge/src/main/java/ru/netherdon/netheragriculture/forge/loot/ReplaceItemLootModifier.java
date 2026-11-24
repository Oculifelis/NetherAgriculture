package ru.netherdon.netheragriculture.forge.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.fml.ModList;
import java.util.Optional;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public class ReplaceItemLootModifier extends LootModifier
{
    private static final Codec<Ingredient> INPUT = ExtraCodecs.JSON.comapFlatMap(json -> {
        try {
            return DataResult.success(Ingredient.fromJson(json, false));
        } catch (RuntimeException error) {
            return DataResult.error(error::toString);
        }
    }, Ingredient::toJson);

    public static final Codec<ReplaceItemLootModifier> CODEC = RecordCodecBuilder.create((instance) ->
        codecStart(instance).and(instance.group(
            INPUT.fieldOf("from").forGetter(ReplaceItemLootModifier::getInput),
            ItemStack.CODEC.fieldOf("to").forGetter(ReplaceItemLootModifier::getReplacement),
            Codec.STRING.optionalFieldOf("unless_mod_loaded").forGetter(modifier -> modifier.unlessModLoaded))
        ).apply(instance, ReplaceItemLootModifier::new)
    );

    private final Optional<String> unlessModLoaded;
    private final Ingredient input;
    private final ItemStack replacement;

    public ReplaceItemLootModifier(LootItemCondition[] conditionsIn, Ingredient input, ItemStack replacement, Optional<String> unlessModLoaded)
    {
        super(conditionsIn);
        this.unlessModLoaded = unlessModLoaded;
        this.input = input;
        this.replacement = replacement;
    }

    @Override
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context)
    {
        if (unlessModLoaded.filter(ModList.get()::isLoaded).isPresent()) return loot;
        for (int i = 0; i < loot.size(); i++)
        {
            ItemStack stack = loot.get(i);
            if (this.getInput().test(stack))
            {
                ItemStack newStack = this.getReplacement().copyWithCount(stack.getCount());
                loot.set(i, newStack);
            }
        }
        return loot;
    }

    public Ingredient getInput()
    {
        return this.input;
    }

    public ItemStack getReplacement()
    {
        return this.replacement;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec()
    {
        return CODEC;
    }
}
