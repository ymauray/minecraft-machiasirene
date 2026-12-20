package fr.machiasirene;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** La flèche de roche en objet : munition d'arc, d'arbalète et de distributeur. */
public class RockArrowItem extends ArrowItem {
	public RockArrowItem(Properties properties) {
		super(properties);
	}

	@Override
	public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity owner, @Nullable ItemStack weapon) {
		return new RockArrow(level, owner, stack.copyWithCount(1), weapon);
	}

	@Override
	public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
		RockArrow arrow = new RockArrow(level, position.x(), position.y(), position.z(), stack.copyWithCount(1));
		arrow.pickup = AbstractArrow.Pickup.ALLOWED;
		return arrow;
	}
}
