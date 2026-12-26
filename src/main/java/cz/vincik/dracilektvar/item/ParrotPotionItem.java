package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.ParrotTransformation;
import cz.vincik.dracilektvar.Transformations;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ParrotPotionItem extends Item {
	public ParrotPotionItem(Properties properties) { super(properties); }
	@Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		if (!level.isClientSide() && user instanceof Player) {
			Transformations.clear(user);
			user.addEffect(new MobEffectInstance(ParrotTransformation.EFFECT, ParrotTransformation.DURATION, 0, false, false, true));
		}
		return super.finishUsingItem(stack, level, user);
	}
}
