package ru.netherdon.netheragriculture.forge.registries;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** Keeps a resource key available during registration and delegates tags and serialization to the bound holder. */
record RegisteredHolder<T>(RegistryObject<T> entry) implements Holder<T> {
    @Override public T value() { return entry.get(); }
    @Override public boolean isBound() { return entry.isPresent(); }
    @Override public boolean is(ResourceLocation id) { return entry.getId().equals(id); }
    @Override public boolean is(ResourceKey<T> key) { return entry.getKey() == key; }
    @Override public boolean is(Predicate<ResourceKey<T>> predicate) { return predicate.test(entry.getKey()); }
    @Override public boolean is(TagKey<T> tag) { return entry.getHolder().orElseThrow().is(tag); }
    @Override public Stream<TagKey<T>> tags() { return entry.getHolder().orElseThrow().tags(); }
    @Override public Either<ResourceKey<T>, T> unwrap() { return Either.left(entry.getKey()); }
    @Override public Optional<ResourceKey<T>> unwrapKey() { return Optional.of(entry.getKey()); }
    @Override public Kind kind() { return Kind.REFERENCE; }
    @Override public boolean canSerializeIn(HolderOwner<T> owner) { return entry.getHolder().orElseThrow().canSerializeIn(owner); }
}
