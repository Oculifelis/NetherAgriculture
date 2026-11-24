package ru.netherdon.netheragriculture.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import ru.netherdon.netheragriculture.blocks.entities.IBlockEntityRendererRegister;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import ru.netherdon.netheragriculture.blocks.GlowingSporesBlock;
import ru.netherdon.netheragriculture.client.particles.GlowingSporeParticle;
import ru.netherdon.netheragriculture.client.particles.GlowingSporesBlockMarker;
import ru.netherdon.netheragriculture.client.particles.IParticleProviderRegister;
import ru.netherdon.netheragriculture.client.screen.BlackFurnaceScreen;
import ru.netherdon.netheragriculture.client.screen.IMenuScreenRegister;
import ru.netherdon.netheragriculture.registries.NABlockEntityTypes;
import ru.netherdon.netheragriculture.registries.NAMenuTypes;
import ru.netherdon.netheragriculture.registries.NAParticleTypes;

@OnlyIn(Dist.CLIENT)
public class NetherAgricultureClient
{
    public static void showSporeMarker(GlowingSporesBlock spores, Level level, BlockPos pos)
    {
        var player = Minecraft.getInstance().player;
        if (player != null && spores.canInteractWith(player.getMainHandItem()))
            level.addParticle(NAParticleTypes.GLOWING_SPORES_MARKER.value(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0, 0);
    }

    public static void initialize()
    {

    }

    public static void registerScreens(IMenuScreenRegister register)
    {
        register.register(NAMenuTypes.BLACK_FURNACE.value(), BlackFurnaceScreen::new);
    }

    public static void registerParticleProviders(IParticleProviderRegister register)
    {
        register.register(NAParticleTypes.FLAME_EFFECT.value(), SpellParticle.Provider::new);
        register.register(NAParticleTypes.GLOWING_SPORE_AIR.value(), GlowingSporeParticle.GlowingSporeAirProvider::new);
        register.register(NAParticleTypes.GLOWING_SPORES_MARKER.value(), GlowingSporesBlockMarker.Provider::new);
    }

    public static void registerBlockEntityRenderers(IBlockEntityRendererRegister register)
    {
        register.register(NABlockEntityTypes.CUSTOM_SIGN.value(), SignRenderer::new);
        register.register(NABlockEntityTypes.CUSTOM_HANGING_SIGN.value(), HangingSignRenderer::new);
    }
}
