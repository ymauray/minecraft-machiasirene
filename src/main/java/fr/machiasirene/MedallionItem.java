package fr.machiasirene;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/**
 * Le médaillon de respiration aquatique, porté à la place du plastron. Il a {@link #CHARGES} charges et en perd
 * une chaque fois que le joueur ressort la tête de l'eau, au moment où il aurait retrouvé ses bulles d'air.
 * Un plongeon trop court pour perdre une bulle ne coûte donc rien. La dernière charge perdue, il se brise.
 */
public class MedallionItem extends Item {
	public static final int CHARGES = 10;
	/** Temps sous l'eau au bout duquel un joueur sans médaillon perd sa première bulle : 300 ticks d'air pour 10 bulles. */
	private static final int FIRST_BUBBLE_TICKS = 30;
	/** Durée de l'effet, renouvelé tant que le joueur est sous l'eau. */
	private static final int EFFECT_TICKS = 60;

	public MedallionItem(Properties properties) {
		super(properties);
	}

	/** À chaque tick, côté serveur : fait respirer celui qui le porte, et compte ses sorties de l'eau. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (slot != EquipmentSlot.CHEST || !(owner instanceof Player player)) {
			return;
		}
		int submerged = player.getAttachedOrElse(Machiasirene.SUBMERGED_TICKS, 0);
		if (player.isUnderWater()) {
			MobEffectInstance breathing = player.getEffect(MobEffects.WATER_BREATHING);
			if (breathing != null && (breathing.isInfiniteDuration() || breathing.getDuration() > EFFECT_TICKS)) {
				return; // une potion le fait déjà respirer : le médaillon se repose
			}
			player.setAttached(Machiasirene.SUBMERGED_TICKS, submerged + 1);
			if (breathing == null || breathing.getDuration() <= EFFECT_TICKS / 2) {
				player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, EFFECT_TICKS, 0, true, false, true));
			}
		} else if (submerged > 0) {
			player.removeAttached(Machiasirene.SUBMERGED_TICKS);
			if (submerged >= FIRST_BUBBLE_TICKS) {
				stack.hurtAndBreak(1, player, EquipmentSlot.CHEST);
			}
		}
	}

	/** Les charges restantes, dans l'infobulle. */
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("item.machiasirene.siren_medallion.charges", stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage())
				.withStyle(ChatFormatting.AQUA));
	}
}
