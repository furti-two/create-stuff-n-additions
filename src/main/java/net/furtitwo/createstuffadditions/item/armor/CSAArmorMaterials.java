package net.furtitwo.createstuffadditions.item.armor;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every armour material of the mod. Ids and values are unchanged from the MCreator versions.
 * Powered chestplates use an invisible texture layer: their visible geometry comes from the custom armour models.
 * <p>
 * PORT: NeoForge {@code RegisterEvent} -> eager {@link Registry#registerForHolder} during class init.
 * {@link #init()} must be called from {@code onInitialize} BEFORE the items are registered.
 */
public final class CSAArmorMaterials {
	private static final Supplier<Ingredient> ANDESITE = () -> Ingredient.of(Items.IRON_INGOT, Blocks.ANDESITE);
	private static final Supplier<Ingredient> COPPER_INGOT = () -> Ingredient.of(Items.COPPER_INGOT);

	public static final Holder<ArmorMaterial> ANDESITE_JETPACK = make("andesite_jetpack", 6, ANDESITE, 0f, 0f);
	public static final Holder<ArmorMaterial> BRASS_JETPACK = make("brass_jetpack", 6, () -> Ingredient.EMPTY, 0f, 0.1f);
	public static final Holder<ArmorMaterial> COPPER_JETPACK = make("copper_jetpack", 6, COPPER_INGOT, 0f, 0f);
	public static final Holder<ArmorMaterial> NETHERITE_JETPACK = make("netherite_jetpack", 8, () -> Ingredient.of(Items.NETHERITE_INGOT), 3f, 0.1f);
	public static final Holder<ArmorMaterial> ANDESITE_EXOSKELETON = make("andesite_exoskeleton", 7, ANDESITE, 0f, 0f);
	// Same tag id as the NeoForge version ("forge:" namespace, likely meant "c:ingots/brass")
	public static final Holder<ArmorMaterial> BRASS_EXOSKELETON = make("brass_exoskeleton", 8, () -> Ingredient.of(tag("forge:ingots/brass")), 0f, 0.1f);
	public static final Holder<ArmorMaterial> COPPER_EXOSKELETON = make("copper_exoskeleton", 6, COPPER_INGOT, 0f, 0f);
	public static final Holder<ArmorMaterial> NETHERITE_EXOSKELETON = make("netherite_exoskeleton", 9, () -> Ingredient.of(Items.NETHERITE_INGOT), 3f, 0.1f);
	// Plain armour sets, textured by their own layer (textures/models/armor/<name>_layer_1/2.png)
	public static final Holder<ArmorMaterial> BRASS = make("brass", 2, 7, SoundEvents.ARMOR_EQUIP_GOLD, () -> Ingredient.of(tag("c:ingots/brass")), "create_sa:brass", 0f, 0.1f);
	public static final Holder<ArmorMaterial> COPPER = make("copper", 1, 6, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(tag("c:ingots/copper")), "create_sa:copper", 0f, 0f);
	public static final Holder<ArmorMaterial> ZINC = make("zinc", 2, 6, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(tag("c:ingots/zinc")), "create_sa:zinc", 0f, 0f);
	public static final Holder<ArmorMaterial> SLIME = make("slime", 2, 6, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SLIME_BLOCK_PLACE), () -> Ingredient.of(Items.SLIME_BALL),
			"create_sa:slime", 0f, 0f);

	private CSAArmorMaterials() {
	}

	/** Forces class loading, which registers every material. */
	public static void init() {
	}

	private static TagKey<Item> tag(String id) {
		return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
	}

	/** Powered chestplate material: netherite equip sound and an invisible texture layer. */
	private static Holder<ArmorMaterial> make(String name, int chest, Supplier<Ingredient> repair, float toughness, float knockback) {
		return make(name, 2, chest, SoundEvents.ARMOR_EQUIP_NETHERITE, repair, "create_sa:invisible", toughness, knockback);
	}

	/** Defense: helmet 2, leggings 5, the given boots and chestplate values; enchantability 9. */
	private static Holder<ArmorMaterial> make(String name, int boots, int chest, Holder<SoundEvent> equipSound, Supplier<Ingredient> repair, String layer, float toughness,
			float knockback) {
		ArmorMaterial material = new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
			map.put(ArmorItem.Type.BOOTS, boots);
			map.put(ArmorItem.Type.LEGGINGS, 5);
			map.put(ArmorItem.Type.CHESTPLATE, chest);
			map.put(ArmorItem.Type.HELMET, 2);
			map.put(ArmorItem.Type.BODY, chest);
		}), 9, equipSound, repair, List.of(new ArmorMaterial.Layer(ResourceLocation.parse(layer))), toughness, knockback);
		return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath("create_sa", name), material);
	}
}
