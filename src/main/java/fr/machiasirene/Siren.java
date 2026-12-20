package fr.machiasirene;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * La sirène machiavélique : elle nage seule sur son territoire et charme les joueurs qu'elle voit passer.
 *
 * <p>Cette classe porte la créature : son apparence, sa nage, son territoire et la sauvegarde.
 * Le chant et ses règles sont dans {@link SirenSong}, l'affichage dans {@code SirenRenderer}.
 */
public class Siren extends WaterAnimal {
	/** Distance minimale entre deux sirènes, en blocs. */
	public static final double SPACING = 64.0;
	/** Elle ne s'éloigne pas plus que cela de l'endroit où elle est apparue. */
	private static final int TERRITORY = 16;
	/** Nombre de flèches de roche pour la tuer. */
	private static final int ARROWS_TO_KILL = 4;
	/** Hauteur d'eau qu'il lui faut, en blocs. */
	private static final int HEIGHT = 3;

	private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Siren.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_SINGING = SynchedEntityData.defineId(Siren.class, EntityDataSerializers.BOOLEAN);

	private final SirenSong song = new SirenSong(this);
	/** Le centre de son territoire : là où elle est apparue. */
	private @Nullable BlockPos home;
	/** L'heure de jeu de son apparition : de deux sirènes trop proches, la plus ancienne reste. */
	private long born = -1L;

	/** Passage progressif de la nage au chant (0 à 1), calculé par le client pour l'animation. */
	private float singAmount;
	private float oldSingAmount;

	public Siren(EntityType<? extends Siren> type, Level level) {
		super(type, level);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.02F, 0.1F, true);
	}

	/** Vingt points de vie, comme un joueur, et une nage tranquille. */
	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.7);
	}

	/** Les conditions du poulpe (dans l'eau, près de la surface), et aucune autre sirène à moins de 64 blocs. */
	public static boolean checkSpawnRules(EntityType<Siren> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		if (!checkSurfaceWaterAnimalSpawnRules(type, level, reason, pos, random)) {
			return false;
		}
		Vec3 center = Vec3.atBottomCenterOf(pos);
		return level.getEntitiesOfClass(Siren.class, AABB.ofSize(center, 4 * SPACING, 4 * SPACING, 4 * SPACING),
				other -> other.isAlive() && other.isTooCloseTo(center)).isEmpty();
	}

	/** Cet endroit est-il à moins de 64 blocs d'elle ou du centre de son territoire ? */
	private boolean isTooCloseTo(Vec3 pos) {
		return position().distanceTo(pos) < SPACING || home != null && Vec3.atBottomCenterOf(home).distanceTo(pos) < SPACING;
	}

	/** Les autres sirènes chargées des environs. */
	private List<Siren> neighbours() {
		return level().getEntitiesOfClass(Siren.class, getBoundingBox().inflate(2 * SPACING), other -> other != this && other.isAlive());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, 0);
		builder.define(DATA_SINGING, false);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new PatrolGoal(this));
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WaterBoundPathNavigation(this, level);
	}

	/** Dans l'eau, elle glisse dans la direction voulue, sans couler. */
	@Override
	protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
		moveRelative(getSpeed(), input);
		move(MoverType.SELF, getDeltaMovement());
		setDeltaMovement(getDeltaMovement().scale(0.9).add(0.0, -0.005, 0.0));
	}

	/** Une sirène qui apparaît reçoit une des cinq apparences au hasard, et la garde. */
	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		setVariant(SirenVariant.random(level.getRandom()));
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	public SirenVariant getVariant() {
		return SirenVariant.byOrdinal(entityData.get(DATA_VARIANT));
	}

	public void setVariant(SirenVariant variant) {
		entityData.set(DATA_VARIANT, variant.ordinal());
	}

	public boolean isSinging() {
		return entityData.get(DATA_SINGING);
	}

	public SirenSong getSong() {
		return song;
	}

	/** De 0 (elle nage) à 1 (elle chante), entre deux ticks ; côté client. */
	public float getSingAmount(float partialTick) {
		return Mth.lerp(partialTick, oldSingAmount, singAmount);
	}

	/** Côté client : la pose de chant arrive et repart en douceur. */
	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oldSingAmount = singAmount;
			singAmount = Mth.approach(singAmount, isSinging() ? 1.0F : 0.0F, 0.15F);
		}
	}

	/** Le cerveau de la sirène, côté serveur : son territoire, puis son chant. */
	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (home == null) {
			home = blockPosition();
		}
		if (born < 0) {
			born = level.getGameTime();
			if (leaveIfCrowded(level)) {
				level.players().stream().filter(player -> player.distanceTo(this) < 16.0F)
						.forEach(player -> player.sendOverlayMessage(Component.translatable("message.machiasirene.too_close")));
				return;
			}
		} else if (tickCount % 20 == 0 && leaveIfCrowded(level)) {
			return;
		}

		ServerPlayer target = song.tick(level);
		entityData.set(DATA_SINGING, target != null);
		if (target != null) {
			faceAndSing(level, target);
		}
	}

	/**
	 * Deux sirènes à moins de 64 blocs : la plus récente disparaît dans un nuage de bulles.
	 * Cela couvre l'œuf, les commandes et les sirènes retrouvées dans un chunk qui vient de se charger.
	 */
	private boolean leaveIfCrowded(ServerLevel level) {
		Vec3 center = Vec3.atBottomCenterOf(home);
		for (Siren other : neighbours()) {
			boolean older = other.born >= 0 && (other.born < born || other.born == born && other.getUUID().compareTo(getUUID()) < 0);
			if (older && Vec3.atBottomCenterOf(other.home).distanceTo(center) < SPACING) {
				level.sendParticles(ParticleTypes.BUBBLE, getX(), getY(0.5), getZ(), 60, 0.4, 1.0, 0.4, 0.1);
				discard();
				return true;
			}
		}
		return false;
	}

	/** Elle s'arrête, se tourne vers sa cible et laisse échapper des notes de musique. */
	private void faceAndSing(ServerLevel level, ServerPlayer target) {
		getNavigation().stop();
		float wanted = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
		setYRot(Mth.approachDegrees(getYRot(), wanted, 20.0F));
		yBodyRot = getYRot();
		yHeadRot = getYRot();
		if (tickCount % 4 == 0) {
			// Avec un nombre de 0, le premier décalage choisit la couleur de la note.
			level.sendParticles(ParticleTypes.NOTE, getRandomX(1.2), getEyeY() + 0.3 + random.nextDouble() * 0.5, getRandomZ(1.2),
					0, random.nextInt(25) / 24.0, 0.0, 0.0, 1.0);
		}
	}

	/** Rien ne l'atteint, sauf une flèche de roche (et {@code /kill}, ou le vide). */
	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		return !(source.getDirectEntity() instanceof RockArrow) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
				|| super.isInvulnerableTo(level, source);
	}

	/** Chaque flèche de roche retire un quart de sa vie, quelle que soit sa vitesse et même en rafale. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.getDirectEntity() instanceof RockArrow) {
			damageCooldownTime = 0;
			return super.hurtServer(level, source, getMaxHealth() / ARROWS_TO_KILL);
		}
		return super.hurtServer(level, source, damage);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.DOLPHIN_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("machiasirene_variant", getVariant().getName());
		output.putLong("machiasirene_born", born);
		if (home != null) {
			output.store("machiasirene_home", BlockPos.CODEC, home);
		}
		output.store("machiasirene_charmed", SirenSong.Immunity.CODEC.listOf(), song.getImmunities());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setVariant(SirenVariant.byName(input.getStringOr("machiasirene_variant", "")));
		born = input.getLongOr("machiasirene_born", -1L);
		home = input.read("machiasirene_home", BlockPos.CODEC).orElse(null);
		song.setImmunities(input.read("machiasirene_charmed", SirenSong.Immunity.CODEC.listOf()).orElse(List.of()));
	}

	/** Elle flâne dans son territoire, là où l'eau est assez haute et loin des autres sirènes. */
	private static class PatrolGoal extends RandomStrollGoal {
		private final Siren siren;

		PatrolGoal(Siren siren) {
			super(siren, 1.0, 40);
			this.siren = siren;
		}

		@Override
		public boolean canUse() {
			return !siren.isSinging() && super.canUse();
		}

		/** Un point d'eau au hasard autour du centre du territoire, ou {@code null} si aucun ne convient. */
		@Override
		protected @Nullable Vec3 getPosition() {
			if (siren.home == null || !(siren.level() instanceof ServerLevel level)) {
				return null;
			}
			List<Siren> neighbours = siren.neighbours();
			RandomSource random = siren.getRandom();
			for (int attempt = 0; attempt < 10; attempt++) {
				BlockPos pos = siren.home.offset(
						random.nextIntBetweenInclusive(-TERRITORY, TERRITORY),
						random.nextIntBetweenInclusive(-6, 6),
						random.nextIntBetweenInclusive(-TERRITORY, TERRITORY));
				Vec3 target = Vec3.atBottomCenterOf(pos);
				if (level.isLoaded(pos) && isDeepEnough(level, pos) && neighbours.stream().noneMatch(other -> other.isTooCloseTo(target))) {
					return target;
				}
			}
			return null;
		}

		private static boolean isDeepEnough(ServerLevel level, BlockPos pos) {
			for (int y = 0; y < HEIGHT; y++) {
				if (!SirenSong.isOpenWater(level, pos.above(y))) {
					return false;
				}
			}
			return true;
		}
	}
}
