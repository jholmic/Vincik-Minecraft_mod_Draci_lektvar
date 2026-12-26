package cz.vincik.dracilektvar;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class SmallTransformation extends MobEffect {
	public static final int DURATION = 20 * 60 * 3;
	public static final float SCALE = 0.5F / 1.8F;
	public static final int TRANSITION_TICKS = 40;
	public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(
		BuiltInRegistries.MOB_EFFECT, DraciLektvar.id("small_form"), new SmallTransformation());
	private SmallTransformation() { super(MobEffectCategory.BENEFICIAL, 0x599a31); }

	public static float scale(LivingEntity entity, float partialTick) {
		var effect = entity.getEffect(EFFECT);
		if (effect == null) return 1.0F;
		if (effect.isInfiniteDuration()) return SCALE;
		float progress = Math.clamp((DURATION - effect.getDuration() + partialTick) / TRANSITION_TICKS, 0.0F, 1.0F);
		return 1.0F + (SCALE - 1.0F) * progress;
	}
}
