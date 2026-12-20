package fr.machiasirene.test;

import fr.machiasirene.Machiasirene;
import fr.machiasirene.Siren;
import fr.machiasirene.SirenVariant;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.entity.EntityTypeTest;

/**
 * Les règles de la sirène, vérifiées avec un vrai joueur dans un monde solo, et des captures d'écran
 * (dans {@code build/run/clientGameTest/screenshots/}).
 *
 * <p>Le décor : un bassin de 12 blocs de profondeur, de x = -20 à 20 et z = -20 à 20, sol à y = 100,
 * surface à y = 112. La sirène est à (0, 108, 0).
 */
public class SirenClientTest implements FabricClientGameTest {
	private TestServerContext server;
	private ClientGameTestContext context;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		TestWorldSave save;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			server = world.getServer();
			save = world.getWorldSave();
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("time set noon");
			server.runCommand("gamemode creative @a");
			server.runCommand("tp @a 0 140 0");
			context.waitTicks(20);
			server.runCommand("fill -21 99 -21 21 112 -1 minecraft:stone");
			server.runCommand("fill -21 99 0 21 112 21 minecraft:stone");
			server.runCommand("fill -20 101 -20 20 112 20 minecraft:water");
			context.waitTicks(40);

			natural();
			portraits();
			charm();
		}
		try (TestSingleplayerContext world = save.open()) {
			server = world.getServer();
			context.waitTicks(40);
			check("répit et apparence gardés après avoir quitté le monde", immune() && siren().getVariant() == SirenVariant.PINK);
			clear();
			escape();
			hide();
			spacing();
		}
	}

	/** Elle fait partie des apparitions naturelles de l'océan, comme le poulpe, mais pas de la plaine. */
	private void natural() {
		check("pas dans la plaine", !server.computeOnServer(SirenClientTest::spawnsInPool));
		server.runCommand("fillbiome -8 101 -8 8 112 8 minecraft:ocean");
		check("apparaît dans l'océan", server.computeOnServer(SirenClientTest::spawnsInPool));
	}

	private static boolean spawnsInPool(MinecraftServer server) {
		return server.overworld().environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, new BlockPos(0, 106, 0))
				.getMobsToSpawn(MobCategory.WATER_CREATURE).unwrap().stream()
				.anyMatch(entry -> entry.value().type() == Machiasirene.SIREN);
	}

	/** Une capture de chaque variante, puis du chant. */
	private void portraits() {
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		server.runCommand("gamemode spectator @a");
		int x = -6;
		for (SirenVariant variant : SirenVariant.values()) {
			server.runCommand("summon machiasirene:siren " + x + " 105 0 {NoAI:1b,Rotation:[0f,0f],machiasirene_variant:\"" + variant.getName() + "\"}");
			x += 3;
		}
		server.runCommand("tp @a 0 105 7 180 5");
		context.waitTicks(60);
		context.takeScreenshot("variantes");
		server.runCommand("tp @a 6 105 5 135 5");
		context.waitTicks(20);
		context.takeScreenshot("profil");
		clear();
	}

	/** Trop près pendant deux secondes : ralenti, puis au fond, sous la sirène, et tranquille ensuite. */
	private void charm() {
		summon("pink");
		server.runCommand("tp @a 0 108 6 180 0");
		server.runCommand("gamemode survival @a");
		context.waitTicks(15);
		check("elle chante", siren().isSinging());
		check("le joueur est ralenti", server.computeOnServer(s -> player(s).hasEffect(MobEffects.SLOWNESS)));
		check("pas encore charmé", !immune());
		context.takeScreenshot("chant");
		context.waitTicks(35);
		check("charmé", immune());
		double[] at = server.computeOnServer(s -> new double[] {player(s).getX(), player(s).getY(), player(s).getZ(), siren(s).getX(), siren(s).getZ()});
		check("au fond, y = " + at[1], at[1] >= 101.0 && at[1] < 102.5);
		check("à la verticale de la sirène", Math.hypot(at[0] - at[3], at[2] - at[4]) < 2.0);
		context.takeScreenshot("charme");
		context.waitTicks(50);
		check("plus de chant pendant le répit", !siren().isSinging());
		server.runCommand("gamemode creative @a");
	}

	/** Parti à temps : rien n'arrive. */
	private void escape() {
		server.runCommand("gamemode survival @a");
		server.runCommand("tp @a 0 108 6 180 0");
		summon("coral");
		context.waitTicks(15);
		check("elle chante avant la fuite", siren().isSinging());
		server.runCommand("tp @a 0 113 -21");
		context.waitTicks(45);
		check("échappé", !immune());
		clear();
	}

	/** Derrière un mur, elle ne voit pas sa cible. En créatif, elle l'ignore. */
	private void hide() {
		server.runCommand("gamemode survival @a");
		server.runCommand("fill -20 101 3 20 120 3 minecraft:stone");
		server.runCommand("tp @a 0 113 6");
		summon("kelp");
		context.waitTicks(60);
		check("pas de chant à travers un mur", !siren().isSinging() && !immune());
		server.runCommand("gamemode creative @a");
		server.runCommand("fill -20 101 3 20 112 3 minecraft:water");
		server.runCommand("fill -20 113 3 20 120 3 minecraft:air");
		context.waitTicks(60);
		check("pas de chant en créatif", !siren().isSinging() && !immune());
		clear();
	}

	/** La seconde sirène à moins de 64 blocs disparaît, la première reste. */
	private void spacing() {
		summon("blond");
		context.waitTicks(5);
		server.runCommand("summon machiasirene:siren 15 105 15 {machiasirene_variant:\"black\"}");
		context.waitTicks(5);
		check("une seule sirène", server.computeOnServer(s -> sirens(s).size()) == 1);
		check("la première reste", siren().getVariant() == SirenVariant.BLOND);
	}

	private void summon(String variant) {
		server.runCommand("summon machiasirene:siren 0 108 0 {machiasirene_variant:\"" + variant + "\"}");
	}

	private void clear() {
		server.runCommand("kill @e[type=machiasirene:siren]");
		server.runCommand("gamemode creative @a");
		context.waitTicks(25);
	}

	private boolean immune() {
		return server.computeOnServer(s -> siren(s).getSong().isImmune(player(s)));
	}

	private Siren siren() {
		return server.computeOnServer(SirenClientTest::siren);
	}

	private static Siren siren(MinecraftServer server) {
		return sirens(server).getFirst();
	}

	private static List<? extends Siren> sirens(MinecraftServer server) {
		return server.overworld().getEntities(EntityTypeTest.forClass(Siren.class), Siren::isAlive);
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void check(String what, boolean ok) {
		System.out.println("[" + Machiasirene.MOD_ID + "] " + (ok ? "OK    " : "ECHEC ") + what);
		if (!ok) {
			throw new AssertionError(what);
		}
	}
}
