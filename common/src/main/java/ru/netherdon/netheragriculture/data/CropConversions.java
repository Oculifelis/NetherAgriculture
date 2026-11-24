package ru.netherdon.netheragriculture.data;

import ru.netherdon.netheragriculture.NetherAgriculture;
import net.minecraft.world.level.block.DoublePlantBlock;
import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** A read-only map backed by the current block tags. Each tag names its result block. */
public final class CropConversions<T extends Block> extends AbstractMap<Block, T> {
    public static final CropConversions<Block> FARMLANDS = new CropConversions<>("tills_to", Block.class);
    public static final CropConversions<DoublePlantBlock> TALL_PLANTS = new CropConversions<>("grows_into", DoublePlantBlock.class);
    public static final CropConversions<Block> STRIPPED_LOGS = new CropConversions<>("strips_to", Block.class);
    public static final CropConversions<Block> VINE_FRUITS = new CropConversions<>("vine_fruit", Block.class);
    private volatile Map<Block, T> current = Map.of();
    private final String prefix;
    private final Class<T> resultType;

    private CropConversions(String folder, Class<T> resultType) {
        this.prefix = folder + "/";
        this.resultType = resultType;
    }

    public static void reload() {
        FARMLANDS.rebuild();
        TALL_PLANTS.rebuild();
        STRIPPED_LOGS.rebuild();
        VINE_FRUITS.rebuild();
        ru.netherdon.netheragriculture.events.NABlockTransforms.reload();
    }

    private void rebuild() {
        Map<Block, T> next = new LinkedHashMap<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            T result = resolve(block);
            if (result != null) next.put(block, result);
        }
        current = java.util.Collections.unmodifiableMap(next);
    }

    private T resolve(Block source) {
        return source.builtInRegistryHolder().tags().map(tag -> tag.location())
                .filter(id -> id.getNamespace().equals(NetherAgriculture.ID) && id.getPath().startsWith(prefix))
                .sorted().map(id -> id.getPath().substring(prefix.length()))
                .filter(path -> path.indexOf('/') > 0)
                .map(path -> Identifier.tryParse(path.replaceFirst("/", ":")))
                .filter(java.util.Objects::nonNull).flatMap(id -> BuiltInRegistries.BLOCK.getOptional(id).stream())
                .filter(resultType::isInstance).map(resultType::cast).findFirst().orElse(null);
    }

    @Override
    public T get(Object key) {
        return current.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return current.containsKey(key);
    }

    @Override
    public Set<Entry<Block, T>> entrySet() {
        return current.entrySet();
    }
}
