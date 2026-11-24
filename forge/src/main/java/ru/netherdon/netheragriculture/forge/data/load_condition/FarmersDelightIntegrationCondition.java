package ru.netherdon.netheragriculture.forge.data.load_condition;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import ru.netherdon.netheragriculture.NetherAgriculture;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.crafting.conditions.ICondition;
import ru.netherdon.netheragriculture.compat.OtherModNames;
import ru.netherdon.netheragriculture.config.NACommonConfig;

public class FarmersDelightIntegrationCondition implements ICondition
{
    public static final ResourceLocation ID = NetherAgriculture.location("farmers_delight_integration");
    public static final IConditionSerializer<FarmersDelightIntegrationCondition> SERIALIZER = new IConditionSerializer<>()
    {
        public ResourceLocation getID() { return ID; }
        public void write(JsonObject json, FarmersDelightIntegrationCondition condition) {}
        public FarmersDelightIntegrationCondition read(JsonObject json) { return new FarmersDelightIntegrationCondition(); }
    };

    @Override
    public boolean test(IContext context)
    {
        return !ModList.get().isLoaded(OtherModNames.FARMERS_DELIGHT)
            || !NACommonConfig.get().modCompatibility.farmersDelight().isFullRecipeIntegrationEnabled();
    }

    @Override
    public ResourceLocation getID()
    {
        return ID;
    }
}
