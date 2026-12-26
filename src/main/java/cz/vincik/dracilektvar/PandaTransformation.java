package cz.vincik.dracilektvar;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class PandaTransformation extends MobEffect {
	public static final int DURATION = 20 * 90;
	public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(
		BuiltInRegistries.MOB_EFFECT, DraciLektvar.id("panda_form"), new PandaTransformation());
	private PandaTransformation() { super(MobEffectCategory.BENEFICIAL, 0x777777); }
}
