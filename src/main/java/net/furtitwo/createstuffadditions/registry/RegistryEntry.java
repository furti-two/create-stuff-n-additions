package net.furtitwo.createstuffadditions.registry;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Fabric replacement for NeoForge's {@code DeferredHolder<R, T>}: an already registered object, kept behind a {@link Supplier}
 * so that the existing {@code .get()} / {@code .getId()} / {@code .getKey()} calls keep compiling.
 * Registration is eager (see {@link ModRegistry}): the owning class must be loaded from {@code onInitialize}.
 *
 * @param <R> registry type (e.g. {@code EntityType<?>})
 * @param <T> concrete type of the registered object
 */
public class RegistryEntry<R, T extends R> implements Supplier<T> {
	private final ResourceKey<R> key;
	private final Holder<R> holder;

	protected RegistryEntry(ResourceKey<R> key, Holder<R> holder) {
		this.key = key;
		this.holder = holder;
	}

	@Override
	@SuppressWarnings("unchecked")
	public T get() {
		return (T) holder.value();
	}

	/** Same as {@link #get()}, mirrors {@code Holder.value()}. */
	public T value() {
		return get();
	}

	public ResourceLocation getId() {
		return key.location();
	}

	public ResourceKey<R> getKey() {
		return key;
	}

	/** The vanilla holder, for APIs taking a {@code Holder<R>} (e.g. armor materials, sound events, attributes). */
	public Holder<R> holder() {
		return holder;
	}

	/** NeoForge {@code DeferredHolder.getDelegate()} equivalent. */
	public Holder<R> getDelegate() {
		return holder;
	}

	public boolean is(ResourceLocation id) {
		return key.location().equals(id);
	}

	@Override
	public String toString() {
		return "RegistryEntry{" + key + "}";
	}
}
