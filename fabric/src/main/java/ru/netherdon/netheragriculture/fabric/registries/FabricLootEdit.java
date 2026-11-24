package ru.netherdon.netheragriculture.fabric.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.config.settings.common.LootModifierSettings;

public record FabricLootEdit(Gate gate, Optional<String> withoutMod, Optional<Identifier> extraPool,
                             Map<Item, Replacement> replacements) {
    static final ResourceKey<Registry<FabricLootEdit>> REGISTRY = ResourceKey.createRegistryKey(NetherAgriculture.location("loot_edit"));
    static final Codec<FabricLootEdit> CODEC = RecordCodecBuilder.create(i -> i.group(
            StringRepresentable.fromEnum(Gate::values).optionalFieldOf("gate", Gate.ALWAYS).forGetter(FabricLootEdit::gate),
            Codec.STRING.optionalFieldOf("without_mod").forGetter(FabricLootEdit::withoutMod),
            Identifier.CODEC.optionalFieldOf("extra_pool").forGetter(FabricLootEdit::extraPool),
            Codec.unboundedMap(BuiltInRegistries.ITEM.byNameCodec(), Replacement.CODEC)
                    .optionalFieldOf("replacements", Map.of()).forGetter(FabricLootEdit::replacements)
    ).apply(i, FabricLootEdit::new));

    public record Replacement(Holder<Item> result, boolean removeSmelting) {
        static final Codec<Replacement> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("result").forGetter(Replacement::result),
                Codec.BOOL.optionalFieldOf("remove_smelting", false).forGetter(Replacement::removeSmelting)
        ).apply(i, Replacement::new));
    }

    public enum Gate implements StringRepresentable {
        ALWAYS, NETHER_BRIDGE, STRIDER, BASTION_STABLE, HOGLIN;
        public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }

    boolean enabled(LootModifierSettings settings) {
        if (withoutMod.filter(FabricLoader.getInstance()::isModLoaded).isPresent()) return false;
        return switch (gate) {
            case ALWAYS -> true;
            case NETHER_BRIDGE -> settings.fabric().isNetherBridgeEnabled();
            case STRIDER -> settings.fabric().isStriderEnabled();
            case BASTION_STABLE -> settings.fabric().isBastionHoglinStableEnabled();
            case HOGLIN -> settings.fabric().isHoglinEnabled();
        };
    }
}
