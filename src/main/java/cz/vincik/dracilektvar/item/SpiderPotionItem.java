package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.ChickenTransformation;
import cz.vincik.dracilektvar.SpiderTransformation;
import cz.vincik.dracilektvar.SmallTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SpiderPotionItem extends Item {
	public SpiderPotionItem(Properties properties) { super(properties); }
	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		if (!level.isClientSide() && user instanceof Player) {
            cz.vincik.dracilektvar.Transformations.clear(user);
			user.removeEffect(SmallTransformation.EFFECT); user.removeEffect(cz.vincik.dracilektvar.WardenTransformation.EFFECT);
			user.removeEffect(WitherTransformation.EFFECT); user.removeEffect(cz.vincik.dracilektvar.WardenTransformation.EFFECT);
			if (user.hasEffect(ChickenTransformation.EFFECT)) {
				user.removeEffect(ChickenTransformation.EFFECT);
				user.removeEffect(MobEffects.SLOW_FALLING);
			}
			user.addEffect(new MobEffectInstance(SpiderTransformation.EFFECT, SpiderTransformation.DURATION, 0, false, false, true));
		}
		return super.finishUsingItem(stack, level, user);
	}
}
