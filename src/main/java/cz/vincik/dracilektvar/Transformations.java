package cz.vincik.dracilektvar;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class Transformations {
	public static void clear(LivingEntity user) {
		boolean chicken = user.hasEffect(ChickenTransformation.EFFECT);
		boolean warden = user.hasEffect(WardenTransformation.EFFECT);
		user.removeEffect(ChickenTransformation.EFFECT);
		user.removeEffect(SpiderTransformation.EFFECT);
		user.removeEffect(SmallTransformation.EFFECT);
		user.removeEffect(LargeTransformation.EFFECT);
		user.removeEffect(WitherTransformation.EFFECT);
		user.removeEffect(WardenTransformation.EFFECT);
		user.removeEffect(DragonTransformation.EFFECT);
		user.removeEffect(ParrotTransformation.EFFECT);
		user.removeEffect(PandaTransformation.EFFECT);
		user.removeEffect(DolphinTransformation.EFFECT);
		user.removeEffect(WhiteSealTransformation.EFFECT);
		if (chicken) user.removeEffect(MobEffects.SLOW_FALLING);
		if (warden) user.removeEffect(MobEffects.SLOWNESS);
	}
	private Transformations() { }
}
