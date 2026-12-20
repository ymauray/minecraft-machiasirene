package fr.machiasirene;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * La flèche de roche, la seule arme qui blesse une sirène (voir {@link Siren#hurtServer}). Contre les autres
 * créatures, c'est une flèche ordinaire. Lourde, elle file sous l'eau comme un trident au lieu de s'y arrêter.
 */
public class RockArrow extends AbstractArrow {
	/** Part de vitesse gardée à chaque tick dans l'eau : celle du trident (0,6 pour une flèche ordinaire). */
	private static final float WATER_INERTIA = 0.99F;

	/** Appelé par le jeu : commande, chargement d'une sauvegarde. */
	public RockArrow(EntityType<? extends RockArrow> type, Level level) {
		super(type, level);
	}

	/** Tirée à l'arc ou à l'arbalète. */
	public RockArrow(Level level, LivingEntity owner, ItemStack pickup, @Nullable ItemStack weapon) {
		super(Machiasirene.ROCK_ARROW, owner, level, pickup, weapon);
	}

	/** Lancée par un distributeur. */
	public RockArrow(Level level, double x, double y, double z, ItemStack pickup) {
		super(Machiasirene.ROCK_ARROW, x, y, z, level, pickup, null);
	}

	@Override
	protected float getWaterInertia() {
		return WATER_INERTIA;
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(Machiasirene.ROCK_ARROW_ITEM);
	}
}
