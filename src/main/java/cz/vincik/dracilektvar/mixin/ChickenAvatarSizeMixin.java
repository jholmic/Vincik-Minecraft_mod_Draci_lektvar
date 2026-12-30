package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.ChickenTransformation;
import cz.vincik.dracilektvar.SpiderTransformation;
import cz.vincik.dracilektvar.SmallTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Avatar.class)
public abstract class ChickenAvatarSizeMixin {
	@Inject(method = "getDefaultDimensions", at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$chickenSize(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
		Avatar self = (Avatar) (Object) this;
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(0.77F, 0.88F).withEyeHeight(0.68F)); return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.DolphinTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(0.9F, 0.6F).withEyeHeight(0.45F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.PandaTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(1.3F, 1.25F).withEyeHeight(1.1F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.ParrotTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(0.5F, 0.9F).withEyeHeight(0.75F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.DragonTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(1.6F, 2.5F).withEyeHeight(2.2F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.WardenTransformation.EFFECT)) { cir.setReturnValue(EntityDimensions.scalable(0.9F, 2.9F).withEyeHeight(2.5F)); return; } if (self instanceof Player && self.tickCount > 0 && self.hasEffect(WitherTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(0.9F, 3.5F).withEyeHeight(2.8F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(SmallTransformation.EFFECT)) {
			float scale = SmallTransformation.scale(self, 0.0F);
			cir.setReturnValue(EntityDimensions.scalable(0.6F * scale, 1.8F * scale).withEyeHeight(1.62F * scale));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(cz.vincik.dracilektvar.LargeTransformation.EFFECT)) {
			float scale = cz.vincik.dracilektvar.LargeTransformation.scale(self, 0.0F);
			cir.setReturnValue(EntityDimensions.scalable(0.6F * scale, 1.8F * scale).withEyeHeight(1.62F * scale));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(SpiderTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(1.4F, 0.9F).withEyeHeight(0.65F));
			return;
		}
		if (self instanceof Player && self.tickCount > 0 && self.hasEffect(ChickenTransformation.EFFECT)) {
			cir.setReturnValue(EntityDimensions.scalable(0.4F, 0.7F).withEyeHeight(0.644F));
		}
	}
}
