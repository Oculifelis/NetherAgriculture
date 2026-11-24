package ru.netherdon.netheragriculture.forge;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import ru.netherdon.netheragriculture.NetherAgriculture;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ForgeItemRules extends SimplePreparableReloadListener<ForgeItemRules.Rules>
{
    private static final ResourceLocation COMPOST = NetherAgriculture.location("item_rules/compostables.json");
    private static final ResourceLocation FUEL = NetherAgriculture.location("item_rules/furnace_fuels.json");
    public static final ForgeItemRules INSTANCE = new ForgeItemRules();

    record Rules(Map<Item, Float> compost, Map<Item, Integer> fuel) {}
    private final Map<Item, Float> priorCompost = new HashMap<>();
    private volatile Rules active = new Rules(Map.of(), Map.of());
    private Rules defaults = active;

    public void loadDefaults()
    {
        defaults = new Rules(compost(bundled(COMPOST)), fuel(bundled(FUEL)));
        setRules(defaults);
    }

    public void reset() { setRules(defaults); }

    public Map<Item, Integer> fuelTimes() { return active.fuel(); }

    public void setFuelTime(FurnaceFuelBurnTimeEvent event)
    {
        Integer ticks = active.fuel().get(event.getItemStack().getItem());
        if (ticks != null) event.setBurnTime(ticks);
    }

    private static JsonObject bundled(ResourceLocation id)
    {
        String path = "/data/" + id.getNamespace() + "/" + id.getPath();
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(ForgeItemRules.class.getResourceAsStream(path), path), StandardCharsets.UTF_8))
        {
            return GsonHelper.parse(reader).getAsJsonObject("values");
        }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static JsonObject layered(ResourceManager manager, ResourceLocation id)
    {
        JsonObject entries = new JsonObject();
        for (var resource : manager.getResourceStack(id))
        {
            try (Reader reader = resource.openAsReader())
            {
                JsonObject layer = GsonHelper.parse(reader);
                if (GsonHelper.getAsBoolean(layer, "replace", false)) entries = new JsonObject();
                for (var entry : GsonHelper.getAsJsonObject(layer, "values").entrySet())
                    entries.add(entry.getKey(), entry.getValue());
            }
            catch (IOException e) { throw new UncheckedIOException(e); }
        }
        return entries;
    }

    private static Item item(String name)
    {
        return BuiltInRegistries.ITEM.getOptional(new ResourceLocation(name)).orElseThrow(
            () -> new IllegalArgumentException("Unknown item " + name));
    }

    private static Map<Item, Float> compost(JsonObject values)
    {
        Map<Item, Float> result = new HashMap<>();
        for (var entry : values.entrySet())
        {
            float chance = GsonHelper.getAsFloat(entry.getValue().getAsJsonObject(), "chance");
            if (!Float.isFinite(chance) || chance < 0 || chance > 1) throw new IllegalArgumentException("Invalid compost chance for " + entry.getKey());
            result.put(item(entry.getKey()), chance);
        }
        return Map.copyOf(result);
    }

    private static Map<Item, Integer> fuel(JsonObject values)
    {
        Map<Item, Integer> result = new HashMap<>();
        for (var entry : values.entrySet())
        {
            int ticks = GsonHelper.getAsInt(entry.getValue().getAsJsonObject(), "burn_time");
            if (ticks < 0) throw new IllegalArgumentException("Negative fuel time for " + entry.getKey());
            result.put(item(entry.getKey()), ticks);
        }
        return Map.copyOf(result);
    }

    @Override
    protected Rules prepare(ResourceManager resources, ProfilerFiller profiler)
    {
        return new Rules(compost(layered(resources, COMPOST)), fuel(layered(resources, FUEL)));
    }

    @Override
    protected void apply(Rules rules, ResourceManager resources, ProfilerFiller profiler)
    {
        setRules(rules);
    }

    private void setRules(Rules rules)
    {
        for (var entry : active.compost().entrySet())
        {
            Item item = entry.getKey();
            if (ComposterBlock.COMPOSTABLES.getFloat(item) != entry.getValue()) continue;
            if (priorCompost.containsKey(item)) ComposterBlock.COMPOSTABLES.put(item, priorCompost.get(item).floatValue());
            else ComposterBlock.COMPOSTABLES.removeFloat(item);
        }
        priorCompost.clear();
        rules.compost().forEach((item, chance) -> {
            if (ComposterBlock.COMPOSTABLES.containsKey(item)) priorCompost.put(item, ComposterBlock.COMPOSTABLES.getFloat(item));
            ComposterBlock.COMPOSTABLES.put(item, chance.floatValue());
        });
        active = rules;
    }
}
