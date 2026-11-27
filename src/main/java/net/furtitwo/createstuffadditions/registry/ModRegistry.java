package net.furtitwo.createstuffadditions.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Small Fabric replacement for NeoForge's {@code DeferredRegister}, internal to the mod.
 * <p>
 * Unlike {@code DeferredRegister}, objects are registered <b>immediately</b> ({@link Registry#registerForHolder}) when
 * {@code register(...)} is called, i.e. during the static initialisation of the owning class. Each registry class therefore
 * has to be class-loaded from {@code ModInitializer.onInitialize} in dependency order (call any static method or field,
 * e.g. an empty {@code init()}). There is no {@code register(IEventBus)} step.
 *
 * <pre>{@code
 * public static final ModRegistry<SoundEvent> REGISTRY = ModRegistry.create(Registries.SOUND_EVENT, MODID);
 * public static final RegistryEntry<SoundEvent, SoundEvent> FOO = REGISTRY.register("foo", () -> SoundEvent.createVariableRangeEvent(...));
 *
 * public static final ModRegistry.Items ITEMS = ModRegistry.createItems(MODID);
 * public static final ItemEntry<Item> BAR = ITEMS.register("bar", () -> new Item(new Item.Properties()));
 * }</pre>
 *
 * @param <R> registry type
 */
public class ModRegistry<R> {
	protected final ResourceKey<? extends Registry<R>> registryKey;
	protected final String namespace;
	private final List<RegistryEntry<R, ? extends R>> entries = new ArrayList<>();
	private Registry<R> registry;

	protected ModRegistry(ResourceKey<? extends Registry<R>> registryKey, String namespace) {
		this.registryKey = registryKey;
		this.namespace = namespace;
	}

	/** Same shape as {@code DeferredRegister.create(Registries.X, MODID)}; works for every built-in (static) registry. */
	public static <R> ModRegistry<R> create(ResourceKey<? extends Registry<R>> registryKey, String namespace) {
		return new ModRegistry<>(registryKey, namespace);
	}

	public static Items createItems(String namespace) {
		return new Items(namespace);
	}

	public static Blocks createBlocks(String namespace) {
		return new Blocks(namespace);
	}

	@SuppressWarnings("unchecked")
	public Registry<R> getRegistry() {
		if (registry == null) {
			registry = (Registry<R>) BuiltInRegistries.REGISTRY.get(registryKey.location());
			if (registry == null)
				throw new IllegalStateException("No built-in registry " + registryKey.location() + " (dynamic registries are data driven)");
		}
		return registry;
	}

	public ResourceKey<? extends Registry<R>> getRegistryKey() {
		return registryKey;
	}

	public String getNamespace() {
		return namespace;
	}

	public ResourceLocation id(String name) {
		return ResourceLocation.fromNamespaceAndPath(namespace, name);
	}

	public <T extends R> RegistryEntry<R, T> register(String name, Supplier<? extends T> factory) {
		return registerWithId(name, id -> factory.get());
	}

	/** NeoForge's {@code register(String, Function<ResourceLocation, T>)} overload, renamed to avoid {@code X::new} ambiguity. */
	public <T extends R> RegistryEntry<R, T> registerWithId(String name, Function<ResourceLocation, ? extends T> factory) {
		Holder<R> holder = registerRaw(name, factory);
		RegistryEntry<R, T> entry = new RegistryEntry<>(ResourceKey.create(registryKey, id(name)), holder);
		entries.add(entry);
		return entry;
	}

	protected Holder<R> registerRaw(String name, Function<ResourceLocation, ? extends R> factory) {
		ResourceLocation id = id(name);
		return Registry.registerForHolder(getRegistry(), id, factory.apply(id));
	}

	protected void track(RegistryEntry<R, ? extends R> entry) {
		entries.add(entry);
	}

	/** Every entry registered through this object, in registration order (NeoForge {@code getEntries()}). */
	public Collection<RegistryEntry<R, ? extends R>> getEntries() {
		return Collections.unmodifiableList(entries);
	}

	/** {@code DeferredRegister.Items} equivalent. */
	public static class Items extends ModRegistry<Item> {
		protected Items(String namespace) {
			super(Registries.ITEM, namespace);
		}

		public <I extends Item> ItemEntry<I> registerItem(String name, Supplier<? extends I> factory) {
			Holder<Item> holder = registerRaw(name, id -> factory.get());
			ItemEntry<I> entry = new ItemEntry<>(ResourceKey.create(Registries.ITEM, id(name)), holder);
			track(entry);
			return entry;
		}

		/** Returns an {@link ItemEntry} (like {@code DeferredRegister.Items.register}) so the result is also an {@code ItemLike}. */
		@Override
		@SuppressWarnings("unchecked")
		public <T extends Item> ItemEntry<T> register(String name, Supplier<? extends T> factory) {
			return registerItem(name, factory);
		}

		@Override
		public <T extends Item> ItemEntry<T> registerWithId(String name, Function<ResourceLocation, ? extends T> factory) {
			Holder<Item> holder = registerRaw(name, factory);
			ItemEntry<T> entry = new ItemEntry<>(ResourceKey.create(Registries.ITEM, id(name)), holder);
			track(entry);
			return entry;
		}

		public <I extends Item> ItemEntry<I> registerItem(String name, Function<Item.Properties, ? extends I> factory, Item.Properties properties) {
			return registerItem(name, () -> factory.apply(properties));
		}

		public ItemEntry<Item> registerSimpleItem(String name, Item.Properties properties) {
			return registerItem(name, () -> new Item(properties));
		}

		public ItemEntry<Item> registerSimpleItem(String name) {
			return registerSimpleItem(name, new Item.Properties());
		}

		public ItemEntry<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties properties) {
			return registerItem(name, () -> new BlockItem(block.get(), properties));
		}

		public ItemEntry<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
			return registerSimpleBlockItem(name, block, new Item.Properties());
		}

		public ItemEntry<BlockItem> registerSimpleBlockItem(BlockEntry<?> block) {
			return registerSimpleBlockItem(block.getId().getPath(), block);
		}
	}

	/** {@code DeferredRegister.Blocks} equivalent. */
	public static class Blocks extends ModRegistry<Block> {
		protected Blocks(String namespace) {
			super(Registries.BLOCK, namespace);
		}

		public <B extends Block> BlockEntry<B> registerBlock(String name, Supplier<? extends B> factory) {
			Holder<Block> holder = registerRaw(name, id -> factory.get());
			BlockEntry<B> entry = new BlockEntry<>(ResourceKey.create(Registries.BLOCK, id(name)), holder);
			track(entry);
			return entry;
		}

		@Override
		public <T extends Block> BlockEntry<T> register(String name, Supplier<? extends T> factory) {
			return registerBlock(name, factory);
		}

		@Override
		public <T extends Block> BlockEntry<T> registerWithId(String name, Function<ResourceLocation, ? extends T> factory) {
			Holder<Block> holder = registerRaw(name, factory);
			BlockEntry<T> entry = new BlockEntry<>(ResourceKey.create(Registries.BLOCK, id(name)), holder);
			track(entry);
			return entry;
		}

		public <B extends Block> BlockEntry<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> factory, BlockBehaviour.Properties properties) {
			return registerBlock(name, () -> factory.apply(properties));
		}

		public BlockEntry<Block> registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
			return registerBlock(name, () -> new Block(properties));
		}
	}
}
