package fr.machiasirene;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.Nullable;

/**
 * Le chant d'une sirène, côté serveur.
 *
 * <p>Dès qu'elle voit un joueur à {@link #RANGE} blocs ou moins, elle chante pour lui : il est ralenti et a
 * {@link #ESCAPE_TICKS} ticks pour s'éloigner ou se cacher. Sinon il est charmé : le voilà au fond de l'eau,
 * à la verticale de la sirène. Elle ne peut ensuite plus le charmer pendant {@link #IMMUNITY_TICKS} ticks.
 */
public final class SirenSong {
	/** Portée du chant, en blocs. */
	public static final double RANGE = 10.0;
	/** Deux secondes pour fuir. */
	public static final int ESCAPE_TICKS = 2 * 20;
	/** Dix minutes de répit, avec cette sirène seulement. */
	public static final int IMMUNITY_TICKS = 10 * 60 * 20;
	/** Lenteur III : assez pour paniquer, pas assez pour être condamné. */
	private static final int SLOWNESS_AMPLIFIER = 2;

	/** Un joueur déjà charmé, et l'heure de jeu à laquelle il pourra l'être de nouveau. */
	record Immunity(UUID player, long until) {
		static final Codec<Immunity> CODEC = RecordCodecBuilder.create(i -> i.group(
				UUIDUtil.CODEC.fieldOf("player").forGetter(Immunity::player),
				Codec.LONG.fieldOf("until").forGetter(Immunity::until)
		).apply(i, Immunity::new));
	}

	private final Siren siren;
	/** Les joueurs pour qui elle chante, et le nombre de ticks qu'il leur reste. */
	private final Map<UUID, Integer> listeners = new HashMap<>();
	/** Les joueurs déjà charmés, et la fin de leur répit. */
	private final Map<UUID, Long> immunities = new HashMap<>();

	SirenSong(Siren siren) {
		this.siren = siren;
	}

	/** Un tick de chant ; renvoie le joueur vers qui se tourner, ou {@code null} si elle ne chante pas. */
	@Nullable ServerPlayer tick(ServerLevel level) {
		immunities.values().removeIf(until -> level.getGameTime() >= until);
		if (!siren.isInWater()) {
			listeners.clear();
			return null;
		}
		finishSongs(level);
		for (ServerPlayer player : level.players()) {
			if (!listeners.containsKey(player.getUUID()) && !isImmune(player) && canEnchant(player)) {
				if (listeners.isEmpty()) {
					level.playSound(null, siren, Machiasirene.SIREN_SONG, siren.getSoundSource(), 1.0F, 1.0F);
				}
				listeners.put(player.getUUID(), ESCAPE_TICKS);
				player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ESCAPE_TICKS, SLOWNESS_AMPLIFIER), siren);
			}
		}
		return nearestListener(level);
	}

	/** Décompte le temps de chacun et, à la fin, charme ceux qui sont restés à portée et en vue. */
	private void finishSongs(ServerLevel level) {
		List<ServerPlayer> charmed = new ArrayList<>();
		for (Iterator<Map.Entry<UUID, Integer>> it = listeners.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Integer> entry = it.next();
			if (entry.getValue() > 1) {
				entry.setValue(entry.getValue() - 1);
				continue;
			}
			it.remove();
			if (level.getPlayerByUUID(entry.getKey()) instanceof ServerPlayer player && canEnchant(player)) {
				charmed.add(player);
			}
		}
		charmed.forEach(player -> charm(level, player));
	}

	/** À portée, en vue, vivant, et ni en créatif ni spectateur. */
	private boolean canEnchant(ServerPlayer player) {
		return player.isAlive() && !player.isCreative() && !player.isSpectator()
				&& siren.distanceToSqr(player) <= RANGE * RANGE && siren.hasLineOfSight(player);
	}

	/** Ce joueur est-il encore dans ses dix minutes de répit ? */
	public boolean isImmune(ServerPlayer player) {
		return immunities.containsKey(player.getUUID());
	}

	/** Emporte le joueur (et le fait descendre de son bateau) au fond de l'eau, sous la sirène. */
	private void charm(ServerLevel level, ServerPlayer player) {
		immunities.put(player.getUUID(), level.getGameTime() + IMMUNITY_TICKS);
		BlockPos bottom = seabedBelow(level, siren.blockPosition());
		player.stopRiding();
		player.teleportTo(bottom.getX() + 0.5, bottom.getY(), bottom.getZ() + 0.5);
		player.resetFallDistance();
		level.playSound(null, bottom, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, siren.getSoundSource(), 1.0F, 0.8F);
		level.sendParticles(ParticleTypes.BUBBLE, bottom.getX() + 0.5, bottom.getY() + 1.0, bottom.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0.1);
		player.sendOverlayMessage(Component.translatable("message.machiasirene.charmed"));
	}

	/** Le dernier bloc d'eau libre en descendant tout droit depuis cette position. */
	static BlockPos seabedBelow(ServerLevel level, BlockPos from) {
		BlockPos pos = from;
		while (pos.getY() > level.getMinY() && isOpenWater(level, pos.below())) {
			pos = pos.below();
		}
		return pos;
	}

	/** De l'eau où l'on peut se tenir (les algues en sont, une dalle immergée non). */
	static boolean isOpenWater(ServerLevel level, BlockPos pos) {
		return level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	/** Le joueur le plus proche parmi ceux pour qui elle chante. */
	private @Nullable ServerPlayer nearestListener(ServerLevel level) {
		ServerPlayer nearest = null;
		for (UUID id : listeners.keySet()) {
			if (level.getPlayerByUUID(id) instanceof ServerPlayer player
					&& (nearest == null || siren.distanceToSqr(player) < siren.distanceToSqr(nearest))) {
				nearest = player;
			}
		}
		return nearest;
	}

	/** Les répits en cours, pour la sauvegarde. */
	List<Immunity> getImmunities() {
		return immunities.entrySet().stream().map(entry -> new Immunity(entry.getKey(), entry.getValue())).toList();
	}

	/** Reprend les répits d'une sauvegarde. */
	void setImmunities(List<Immunity> saved) {
		immunities.clear();
		saved.forEach(immunity -> immunities.put(immunity.player(), immunity.until()));
	}
}
