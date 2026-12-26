package cz.vincik.dracilektvar;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
public final class DragonTransformation extends MobEffect {
	public static final int DURATION = 20 * 60 * 3;
	public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(
		BuiltInRegistries.MOB_EFFECT, DraciLektvar.id("dragon_form"), new DragonTransformation());
	private DragonTransformation() { super(MobEffectCategory.BENEFICIAL, 0xcb4b16); }
}
