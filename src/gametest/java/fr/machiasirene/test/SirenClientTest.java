package fr.machiasirene.test;

import fr.machiasirene.Machiasirene;
import fr.machiasirene.RockArrow;
import fr.machiasirene.Siren;
import fr.machiasirene.SirenVariant;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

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
		if (SirenGallery.ENABLED) {
			return;
		}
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
			clear();
			recipes();
			arrows();
			dispenser();
			loot();
			medallion();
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

		// Neuf minutes et demie, puis la fin des dix minutes, en accéléré.
		fastForward(context, server, 11400);
		check("répit encore là après neuf minutes et demie", immune());
		fastForward(context, server, 600);
		check("répit terminé après dix minutes", !immune());
		server.runCommand("execute at @e[type=machiasirene:siren] run tp @a ~ ~ ~3");
		server.runCommand("gamemode survival @a");
		context.waitTicks(50);
		check("elle charme de nouveau le même joueur", immune());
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

	/** Les deux recettes, telles que posées sur l'établi. */
	private void recipes() {
		ItemStack none = ItemStack.EMPTY;
		check("recette : 4 flèches de roche", server.computeOnServer(s -> {
			ItemStack rock = new ItemStack(Items.STONE);
			ItemStack stick = new ItemStack(Items.STICK);
			ItemStack result = craft(s, 3, 3, List.of(none, rock, none, rock, stick, rock, none, stick, none));
			return result.is(Machiasirene.ROCK_ARROW_ITEM) && result.getCount() == 4;
		}));
		check("recette : médaillon", server.computeOnServer(s -> craft(s, 1, 2,
				List.of(new ItemStack(Items.STRING), new ItemStack(Machiasirene.SIREN_SCALE))).is(Machiasirene.SIREN_MEDALLION)));
	}

	private static ItemStack craft(MinecraftServer server, int width, int height, List<ItemStack> items) {
		CraftingInput input = CraftingInput.of(width, height, items);
		return server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, server.overworld())
				.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
	}

	/** Épée et flèche ordinaire sans effet ; quatre flèches de roche, tirées de 12 blocs sous l'eau, la tuent. */
	private void arrows() {
		server.runCommand("kill @e[type=item]"); // le butin des sirènes des tests précédents
		server.runCommand("tp @a 0 106 18 180 0");
		server.runCommand("summon machiasirene:siren 0 105 0 {NoAI:1b,machiasirene_variant:\"kelp\"}");
		context.waitTicks(5);
		check("insensible à l'épée", !server.computeOnServer(s ->
				siren(s).hurtServer(s.overworld(), s.overworld().damageSources().playerAttack(player(s)), 50.0F)));
		check("insensible à la noyade", !server.computeOnServer(s ->
				siren(s).hurtServer(s.overworld(), s.overworld().damageSources().drown(), 50.0F)));
		server.runCommand("summon minecraft:arrow 0 106 2 {Motion:[0d,0d,-2d]}");
		context.waitTicks(10);
		check("insensible à une flèche ordinaire", health() == 20.0F);
		server.runCommand("kill @e[type=minecraft:arrow]");
		for (int hit = 1; hit <= 4; hit++) {
			server.runCommand("summon machiasirene:rock_arrow 0 106 12 {Motion:[0d,0.05d,-2d]}");
			if (hit == 1) {
				context.waitTicks(3);
				context.takeScreenshot("fleche");
			}
			context.waitTicks(hit == 1 ? 9 : 12);
			float expected = 20.0F - 5.0F * hit;
			check("flèche de roche n° " + hit, hit == 4 ? server.computeOnServer(s -> sirens(s).isEmpty()) : health() == expected);
		}
		context.waitTicks(25);
		check("elle laisse un objet", server.computeOnServer(s -> s.overworld().getEntities(EntityTypeTest.forClass(ItemEntity.class),
				item -> item.getItem().is(Machiasirene.OLD_SHOE) || item.getItem().is(Machiasirene.SIREN_SCALE)).size()) == 1);
		server.runCommand("kill @e[type=item]");
	}

	/** Un distributeur tire la flèche de roche au lieu de la lâcher. */
	private void dispenser() {
		server.runCommand("setblock 0 115 -21 minecraft:dispenser[facing=up]{Items:[{Slot:0b,id:\"machiasirene:rock_arrow\",count:1}]}");
		server.runCommand("setblock 1 115 -21 minecraft:redstone_block");
		context.waitTicks(8);
		check("tirée par un distributeur", server.computeOnServer(s ->
				!s.overworld().getEntities(EntityTypeTest.forClass(RockArrow.class), RockArrow::isAlive).isEmpty()));
		server.runCommand("fill 0 115 -21 1 115 -21 minecraft:air");
		server.runCommand("kill @e[type=machiasirene:rock_arrow]");
	}

	private float health() {
		return server.computeOnServer(s -> siren(s).getHealth());
	}

	/** Mille tirages du butin : environ une écaille sur dix, et une chaussure sinon. */
	private void loot() {
		int[] counts = server.computeOnServer(s -> {
			var table = s.reloadableRegistries().getLootTable(Machiasirene.SIREN.getDefaultLootTable().orElseThrow());
			Siren siren = Machiasirene.SIREN.create(s.overworld(), EntitySpawnReason.COMMAND);
			LootParams params = new LootParams.Builder(s.overworld())
					.withParameter(LootContextParams.THIS_ENTITY, siren)
					.withParameter(LootContextParams.ORIGIN, siren.position())
					.withParameter(LootContextParams.DAMAGE_SOURCE, s.overworld().damageSources().generic())
					.create(LootContextParamSets.ENTITY);
			int[] found = new int[2];
			for (int i = 0; i < 1000; i++) {
				for (ItemStack stack : table.getRandomItems(params)) {
					found[stack.is(Machiasirene.SIREN_SCALE) ? 0 : 1]++;
				}
			}
			return found;
		});
		check("butin : " + counts[0] + " écailles et " + counts[1] + " chaussures sur 1000",
				counts[0] + counts[1] == 1000 && counts[0] > 60 && counts[0] < 140);
	}

	/** Il fait respirer, perd une charge à la sortie de l'eau, pas pour un plongeon éclair, et se brise à la dixième. */
	private void medallion() {
		server.runCommand("effect clear @a");
		server.runCommand("gamemode survival @a");
		server.runCommand("tp @a 0 113 -21 0 0");
		server.runCommand("item replace entity @a armor.chest with machiasirene:siren_medallion");
		context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		context.waitTicks(20);
		context.takeScreenshot("medaillon");
		context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

		dive(10);
		check("un plongeon éclair ne coûte rien", charges() == 10);
		server.runCommand("tp @a 0 101 0");
		context.waitTicks(80);
		check("il respire sous l'eau", server.computeOnServer(s -> player(s).getAirSupply() >= player(s).getMaxAirSupply() - 5));
		check("aucune charge perdue sous l'eau", charges() == 10);
		server.runCommand("tp @a 0 113 -21");
		context.waitTicks(10);
		check("une charge perdue à la sortie", charges() == 9);
		server.runCommand("item replace entity @a armor.chest with machiasirene:siren_medallion[damage=9]");
		dive(45);
		check("brisé après la dernière charge", server.computeOnServer(s -> player(s).getItemBySlot(EquipmentSlot.CHEST).isEmpty()));
	}

	/** Passe ce nombre de ticks au fond du bassin, puis remonte sur le bord. */
	private void dive(int ticks) {
		server.runCommand("tp @a 0 101 0");
		context.waitTicks(ticks);
		server.runCommand("tp @a 0 113 -21");
		context.waitTicks(10);
	}

	private int charges() {
		return server.computeOnServer(s -> {
			ItemStack stack = player(s).getItemBySlot(EquipmentSlot.CHEST);
			return stack.getMaxDamage() - stack.getDamageValue();
		});
	}

	/**
	 * Fait avancer le monde plus vite que le temps réel. Dans un test, {@code tick sprint} n'accélère rien :
	 * le serveur y attend le client à chaque tick.
	 */
	static void fastForward(ClientGameTestContext context, TestServerContext server, int ticks) {
		for (int done = 0; done < ticks; done += 100) {
			server.runOnServer(s -> {
				for (int i = 0; i < 100; i++) {
					s.overworld().tick(() -> true);
				}
			});
			context.waitTick();
		}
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
