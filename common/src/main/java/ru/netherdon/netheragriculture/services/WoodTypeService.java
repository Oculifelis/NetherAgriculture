package ru.netherdon.netheragriculture.services;

import ru.netherdon.netheragriculture.services.forge.WoodTypeServiceImpl;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jetbrains.annotations.Contract;

public final class WoodTypeService
{
    @Contract(pure = true)
    public static WoodType register(WoodType type)
    {
        return WoodTypeServiceImpl.register(type);
    }

    @Contract(pure = true)
    public static BlockSetType registerSetType(BlockSetType type)
    {
        return WoodTypeServiceImpl.registerSetType(type);
    }
}
