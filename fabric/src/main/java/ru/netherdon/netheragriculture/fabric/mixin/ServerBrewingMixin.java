package ru.netherdon.netheragriculture.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ru.netherdon.netheragriculture.fabric.NetherBrewing;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftServer.class)
abstract class ServerBrewingMixin {
    @Shadow public abstract RegistryAccess.Frozen registryAccess();

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/alchemy/PotionBrewing;bootstrap(Lnet/minecraft/world/flag/FeatureFlagSet;)Lnet/minecraft/world/item/alchemy/PotionBrewing;"))
    private PotionBrewing netheragriculture$brewing(FeatureFlagSet flags, Operation<PotionBrewing> original) {
        return NetherBrewing.bootstrap(registryAccess(), flags, original);
    }
}
