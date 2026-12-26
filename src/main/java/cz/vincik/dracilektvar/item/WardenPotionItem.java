package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WardenPotionItem extends Item {
	public WardenPotionItem(Properties properties) { super(properties); }
	@Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		if (!level.isClientSide() && user instanceof Player) {
            cz.vincik.dracilektvar.Transformations.clear(user);
			if (user.hasEffect(ChickenTransformation.EFFECT)) {
				user.removeEffect(ChickenTransformation.EFFECT);
				user.removeEffect(MobEffects.SLOW_FALLING);
			}
			user.removeEffect(SpiderTransformation.EFFECT);
			user.removeEffect(SmallTransformation.EFFECT);
			user.removeEffect(WitherTransformation.EFFECT); user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, WardenTransformation.DURATION, 1, false, false, false)); user.addEffect(new MobEffectInstance(WardenTransformation.EFFECT, WardenTransformation.DURATION, 0, false, false, true));
		}
		return super.finishUsingItem(stack, level, user);
	}
}
