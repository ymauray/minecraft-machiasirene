package fr.machiasirene;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Point d'entrée du mod, commun au client et au serveur : enregistre la sirène, son œuf, son chant
 * et son apparition dans la nature. L'affichage est dans {@link MachiasireneClient}.
 */
public class Machiasirene implements ModInitializer {
	public static final String MOD_ID = "machiasirene";

	/** Fréquence d'apparition, à comparer à celle du poulpe : de 1 (océan) à 10 (océan chaud). */
	private static final int SPAWN_WEIGHT = 3;

	/** La sirène, de la catégorie des créatures aquatiques, comme le poulpe. Elle ne laisse aucun butin. */
	public static final ResourceKey<EntityType<?>> SIREN_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("siren"));
	public static final EntityType<Siren> SIREN = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			SIREN_KEY,
			EntityType.Builder.of(Siren::new, MobCategory.WATER_CREATURE)
					.sized(0.7F, 2.4F)
					.eyeHeight(2.05F)
					.clientTrackingRange(8)
					.noLootTable()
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

	/** Un identifiant dans l'espace de noms du mod, par exemple {@code machiasirene:siren}. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Donne à la sirène ses caractéristiques et la fait apparaître partout où vivent les poulpes. */
	@Override
	public void onInitialize() {
		FabricDefaultAttributeRegistry.register(SIREN, Siren.createAttributes());
		SpawnPlacements.register(SIREN, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Siren::checkSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.spawnsOneOf(EntityTypes.SQUID), MobCategory.WATER_CREATURE, SIREN, SPAWN_WEIGHT, 1, 1);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> output.accept(SIREN_SPAWN_EGG));
	}
}
