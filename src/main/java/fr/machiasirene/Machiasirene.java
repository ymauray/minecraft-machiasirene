package fr.machiasirene;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Point d'entrée du mod, commun au client et au serveur : enregistre la sirène, son œuf, son chant,
 * son apparition dans la nature, et les objets qui vont avec (flèche de roche, butin, médaillon). L'affichage est dans {@link MachiasireneClient}.
 */
public class Machiasirene implements ModInitializer {
	public static final String MOD_ID = "machiasirene";

	/** Fréquence d'apparition, à comparer à celle du poulpe : de 1 (océan) à 10 (océan chaud). */
	private static final int SPAWN_WEIGHT = 3;

	/** La sirène, de la catégorie des créatures aquatiques, comme le poulpe. Son butin est une table de butin du mod. */
	public static final ResourceKey<EntityType<?>> SIREN_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("siren"));
	public static final EntityType<Siren> SIREN = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			SIREN_KEY,
			EntityType.Builder.of(Siren::new, MobCategory.WATER_CREATURE)
					.sized(0.7F, 2.4F)
					.eyeHeight(2.05F)
					.clientTrackingRange(8)
					.build(SIREN_KEY));

	/** L'œuf d'apparition, dans l'onglet créatif des œufs. */
	public static final ResourceKey<Item> SPAWN_EGG_KEY = ResourceKey.create(Registries.ITEM, id("siren_spawn_egg"));
	public static final Item SIREN_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM,
			SPAWN_EGG_KEY,
			new SpawnEggItem(new Item.Properties().setId(SPAWN_EGG_KEY).spawns(SIREN).dispensed(DispenseBehaviorIds.SPAWN_EGG)));

	/** Le chant de la sirène, qui dure le temps laissé au joueur pour fuir. */
	public static final SoundEvent SIREN_SONG = Registry.register(
			BuiltInRegistries.SOUND_EVENT, id("entity.siren.song"), SoundEvent.createVariableRangeEvent(id("entity.siren.song")));

	/** La flèche de roche en vol, aux dimensions d'une flèche ordinaire. */
	public static final ResourceKey<EntityType<?>> ROCK_ARROW_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("rock_arrow"));
	public static final EntityType<RockArrow> ROCK_ARROW = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			ROCK_ARROW_KEY,
			EntityType.Builder.<RockArrow>of(RockArrow::new, MobCategory.MISC)
					.noLootTable()
					.sized(0.5F, 0.5F)
					.eyeHeight(0.13F)
					.clientTrackingRange(4)
					.updateInterval(20)
					.build(ROCK_ARROW_KEY));
	public static final Item ROCK_ARROW_ITEM = registerItem("rock_arrow", RockArrowItem::new,
			new Item.Properties().dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));

	/** Le butin habituel d'une sirène : parfaitement inutile. */
	public static final Item OLD_SHOE = registerItem("old_shoe", Item::new, new Item.Properties());
	/** Une fois sur dix, l'écaille qui sert à fabriquer le médaillon. */
	public static final Item SIREN_SCALE = registerItem("siren_scale", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	/** Le médaillon : ses charges sont sa durabilité, que les coups reçus n'entament pas. */
	public static final Item SIREN_MEDALLION = registerItem("siren_medallion", MedallionItem::new, new Item.Properties()
			.durability(MedallionItem.CHARGES)
			.rarity(Rarity.RARE)
			.dispensed(DispenseBehaviorIds.EQUIPMENT)
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
					.setEquipSound(SoundEvents.ARMOR_EQUIP_CHAIN)
					.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id("siren_medallion")))
					.setDamageOnHurt(false)
					.build()));

	/** Depuis combien de ticks le porteur du médaillon a la tête sous l'eau ; non sauvegardé. */
	public static final AttachmentType<Integer> SUBMERGED_TICKS = AttachmentRegistry.create(id("submerged_ticks"));

	/** Enregistre un objet du mod. */
	private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** Un identifiant dans l'espace de noms du mod, par exemple {@code machiasirene:siren}. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Donne à la sirène ses caractéristiques, la fait apparaître où vivent les poulpes et range les objets. */
	@Override
	public void onInitialize() {
		FabricDefaultAttributeRegistry.register(SIREN, Siren.createAttributes());
		SpawnPlacements.register(SIREN, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Siren::checkSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.spawnsOneOf(EntityTypes.SQUID), MobCategory.WATER_CREATURE, SIREN, SPAWN_WEIGHT, 1, 1);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> output.accept(SIREN_SPAWN_EGG));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> output.insertAfter(Items.ARROW, ROCK_ARROW_ITEM));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(SIREN_MEDALLION));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
			output.accept(SIREN_SCALE);
			output.accept(OLD_SHOE);
		});
	}
}
