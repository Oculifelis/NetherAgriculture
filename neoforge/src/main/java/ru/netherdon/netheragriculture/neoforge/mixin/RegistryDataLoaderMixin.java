package ru.netherdon.netheragriculture.neoforge.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Decoder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import ru.netherdon.netheragriculture.data.VegetationPatch;
import ru.netherdon.netheragriculture.registries.NAConfiguredFeatures;

@Mixin(ResourceManagerRegistryLoadTask.class)
public abstract class RegistryDataLoaderMixin {
    @Shadow @Final private ResourceManager resourceManager;

    @WrapOperation(method = "lambda$load$2", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/resources/RegistryLoadTask$PendingRegistration;loadFromResource(Lcom/mojang/serialization/Decoder;Lnet/minecraft/resources/RegistryOps;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/server/packs/resources/Resource;)Lcom/mojang/datafixers/util/Either;"))
    private <T> Either<T, Exception> netheragriculture$patchVegetation(Decoder<T> decoder, RegistryOps<JsonElement> ops,
            ResourceKey<T> key, Resource resource, Operation<Either<T, Exception>> original) {
        var decoded = original.call(decoder, ops, key, resource);
        if (!key.registry().equals(Registries.FEATURE.identifier()) || decoded.left().isEmpty()) return decoded;
        try {
            var patch = VegetationPatch.load(resourceManager, key.identifier());
            @SuppressWarnings("unchecked")
            T changed = (T)NAConfiguredFeatures.modify(patch, (Feature)decoded.left().get());
            return Either.left(changed);
        } catch (RuntimeException failure) {
            return Either.right(failure);
        }
    }
}
