package fr.machiasirene.test;

import com.mojang.blaze3d.platform.InputConstants;
import fr.machiasirene.Siren;
import fr.machiasirene.SirenVariant;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Les images de la page Modrinth, prises dans un vrai océan, et un relevé des apparitions naturelles.
 * Ne tourne que si la variable d'environnement {@code MACHIASIRENE_GALERIE} est définie ; le test des règles est alors sauté.
 */
public class SirenGallery implements FabricClientGameTest {
	static final boolean ENABLED = System.getenv("MACHIASIRENE_GALERIE") != null;

	private ClientGameTestContext context;
	private TestServerContext server;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!ENABLED) {
			return;
		}
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> {
					settings.setSeed("machiasirene");
					settings.setAllowCommands(true);
				}).create()) {
			server = world.getServer();
			server.runCommand("gamemode creative @a");
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			BlockPos reef = server.computeOnServer(SirenGallery::findReef);
			spawns(reef);
			pictures(reef);
		}
	}

	/** Un endroit de l'océan chaud où le fond est à 10 blocs au moins sous la surface. */
	private static BlockPos findReef(MinecraftServer server) {
		ServerLevel level = server.overworld();
		BlockPos center = level.findClosestBiome3d(biome -> biome.is(Biomes.WARM_OCEAN), BlockPos.ZERO, 6400, 32, 64).getFirst();
		for (int distance = 0; distance < 96; distance += 8) {
			for (int side = 0; side < 4; side++) {
				BlockPos pos = center.offset(side % 2 == 0 ? distance : -distance, 0, side < 2 ? distance : -distance);
				level.getChunk(pos);
				BlockPos floor = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, pos);
				if (level.getSeaLevel() - floor.getY() >= 10 && level.getFluidState(floor).is(FluidTags.WATER)) {
					return floor;
				}
			}
		}
		return level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, center);
	}

	/** Cinq fois deux minutes de jeu en accéléré : combien de sirènes et de poulpes autour du joueur ? */
	private void spawns(BlockPos reef) {
		server.runCommand("gamerule spawn_mobs true");
		server.runCommand("tp @a " + reef.getX() + " 90 " + reef.getZ());
		server.runCommand("execute as @a at @s run setblock ~ ~-1 ~ minecraft:glass");
		context.waitTicks(60);
		for (int round = 1; round <= 5; round++) {
			SirenClientTest.fastForward(context, server, 2400);
			int number = round;
			server.runOnServer(s -> System.out.println("[machiasirene] APPARITIONS après " + 2 * number + " min : "
					+ s.overworld().getEntities(EntityTypeTest.forClass(Siren.class), Siren::isAlive).size() + " sirène(s), "
					+ s.overworld().getEntities(EntityTypeTest.forClass(Squid.class), Squid::isAlive).size() + " poulpe(s)"));
		}
		server.runCommand("gamerule spawn_mobs false");
		server.runCommand("kill @e[type=!player]");
		server.runCommand("kill @e[type=item]");
	}

	private void pictures(BlockPos reef) {
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		server.runCommand("effect give @a minecraft:water_breathing infinite 0 true");
		context.getInput().pressKey(InputConstants.KEY_F1);
		int x = reef.getX();
		int y = reef.getY() + 4;
		int z = reef.getZ();

		// Les cinq sœurs, côte à côte, figées pour la pose.
		server.runCommand("gamemode spectator @a");
		int dx = -4;
		for (SirenVariant variant : SirenVariant.values()) {
			summon(variant, x + dx * 0.9, y - Math.abs(dx) * 0.15, z, ",NoAI:1b");
			dx += 2;
		}
		camera(x, y - 0.3, z + 6.5, 180, 4);
		context.waitTicks(80);
		shoot("sirenes");
		server.runCommand("kill @e[type=machiasirene:siren]");
		context.waitTicks(30);

		// Le chant, vu par la victime.
		server.runCommand("gamemode survival @a");
		camera(x, y, z + 3.5, 180, -2);
		summon(SirenVariant.KELP, x, y, z, "");
		context.waitTicks(28);
		shoot("chant");
		server.runCommand("gamemode creative @a");
		server.runCommand("kill @e[type=machiasirene:siren]");
		server.runCommand("kill @e[type=item]");
		context.waitTicks(30);

		// Le médaillon au cou.
		server.runCommand("item replace entity @a armor.chest with machiasirene:siren_medallion");
		server.runCommand("effect clear @a minecraft:water_breathing");
		camera(x, y, z, 20, 0);
		context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		context.waitTicks(20);
		shoot("medaillon");
	}

	private void summon(SirenVariant variant, double x, double y, double z, String more) {
		server.runCommand("summon machiasirene:siren " + x + " " + y + " " + z
				+ " {Rotation:[0f,0f],machiasirene_variant:\"" + variant.getName() + "\"" + more + "}");
	}

	private void camera(double x, double y, double z, int yaw, int pitch) {
		server.runCommand("tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch);
	}

	private void shoot(String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1920, 1080));
	}
}
