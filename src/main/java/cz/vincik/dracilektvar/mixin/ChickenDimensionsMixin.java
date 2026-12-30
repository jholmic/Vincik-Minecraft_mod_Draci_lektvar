package cz.vincik.dracilektvar.mixin;

import java.util.Collection;
import cz.vincik.dracilektvar.ChickenTransformation;
import cz.vincik.dracilektvar.SpiderTransformation;
import cz.vincik.dracilektvar.SmallTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import cz.vincik.dracilektvar.DragonTransformation;
import cz.vincik.dracilektvar.ParrotTransformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ChickenDimensionsMixin {
	@ModifyArg(method = "travelInWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"), index = 0)
	private float draci_lektvar$dolphinSwimAcceleration(float acceleration) {
		LivingEntity self = (LivingEntity) (Object) this;
		return self instanceof Player && self.hasEffect(cz.vincik.dracilektvar.DolphinTransformation.EFFECT) ? acceleration * 2.5F : acceleration;
	}
	@Unique private static final java.util.Map<ServerPlayer, Float> draci_lektvar$oldFlightSpeeds = new java.util.WeakHashMap<>();
	@Unique private int draci_lektvar$dryTicks;
	@Inject(method = "tick", at = @At("TAIL"))
	private void draci_lektvar$animateSmallDimensions(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof ServerPlayer player && player.hasEffect(cz.vincik.dracilektvar.DolphinTransformation.EFFECT)) {
			if (player.tickCount % 20 == 0) {
				for (ServerPlayer nearby : player.level().getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(10.0), other -> other.distanceToSqr(player) <= 100.0)) {
					var grace = nearby.getEffect(net.minecraft.world.effect.MobEffects.DOLPHINS_GRACE);
					if (grace == null || (grace.getAmplifier() == 0 && grace.getDuration() < 60)) {
						nearby.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.DOLPHINS_GRACE, 80, 0, false, false, true));
					}
				}
			}
			if (player.isInWater()) {
				draci_lektvar$dryTicks = 0;
				player.setAirSupply(player.getMaxAirSupply());

			} else {
				if (++draci_lektvar$dryTicks > 300 && draci_lektvar$dryTicks % 20 == 0) player.hurtServer(player.level(), player.damageSources().drown(), 2.0F);
			}
		}
		if (self instanceof ServerPlayer player && !player.isSpectator()
			&& (player.hasEffect(DragonTransformation.EFFECT) || player.hasEffect(WitherTransformation.EFFECT) || player.hasEffect(ParrotTransformation.EFFECT))
			&& !player.getAbilities().mayfly) {
			draci_lektvar$oldFlightSpeeds.putIfAbsent(player, player.getAbilities().getFlyingSpeed());
			if (player.hasEffect(DragonTransformation.EFFECT)) player.getAbilities().setFlyingSpeed(0.05F);
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}
		if (self instanceof Player && (self.hasEffect(SmallTransformation.EFFECT) || self.hasEffect(cz.vincik.dracilektvar.LargeTransformation.EFFECT))) {
			var effect = self.hasEffect(SmallTransformation.EFFECT) ? self.getEffect(SmallTransformation.EFFECT) : self.getEffect(cz.vincik.dracilektvar.LargeTransformation.EFFECT);
			if (effect != null && !effect.isInfiniteDuration()
				&& effect.getDuration() >= SmallTransformation.DURATION - SmallTransformation.TRANSITION_TICKS - 1) {
				self.refreshDimensions();
			}
		}
	}

	// The client handles an effect-removal packet with removeEffectNoUpdate,
	// so onEffectsRemoved alone does not restore its cached eye height.
	@Inject(method = "removeEffectNoUpdate", at = @At("RETURN"))
	private void draci_lektvar$refreshRemovedEffect(Holder<MobEffect> effect, CallbackInfoReturnable<MobEffectInstance> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player && cir.getReturnValue() != null && effect.equals(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && cir.getReturnValue() != null && effect.equals(cz.vincik.dracilektvar.DolphinTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && cir.getReturnValue() != null && effect.equals(cz.vincik.dracilektvar.PandaTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && cir.getReturnValue() != null && effect.equals(ParrotTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && cir.getReturnValue() != null && (effect.equals(SmallTransformation.EFFECT) || effect.equals(cz.vincik.dracilektvar.LargeTransformation.EFFECT) || effect.equals(cz.vincik.dracilektvar.WardenTransformation.EFFECT) || effect.equals(WitherTransformation.EFFECT) || effect.equals(SpiderTransformation.EFFECT) || effect.equals(ChickenTransformation.EFFECT) || effect.equals(cz.vincik.dracilektvar.DragonTransformation.EFFECT))) self.refreshDimensions();
	}
	@Inject(method = "onEffectAdded", at = @At("TAIL"))
	private void draci_lektvar$onChickenAdded(MobEffectInstance effect, Entity source, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player && effect.getEffect().equals(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && effect.getEffect().equals(cz.vincik.dracilektvar.DolphinTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && effect.getEffect().equals(cz.vincik.dracilektvar.PandaTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && effect.getEffect().equals(ParrotTransformation.EFFECT)) self.refreshDimensions();
		if (self instanceof Player && (effect.getEffect().equals(ChickenTransformation.EFFECT) || effect.getEffect().equals(SpiderTransformation.EFFECT) || effect.getEffect().equals(SmallTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.LargeTransformation.EFFECT) || effect.getEffect().equals(WitherTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.WardenTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.DragonTransformation.EFFECT))) self.refreshDimensions();
		if (self instanceof ServerPlayer player && (effect.getEffect().equals(WitherTransformation.EFFECT) || effect.getEffect().equals(DragonTransformation.EFFECT) || effect.getEffect().equals(ParrotTransformation.EFFECT))) {
			draci_lektvar$oldFlightSpeeds.putIfAbsent(player, player.getAbilities().getFlyingSpeed());
			if (effect.getEffect().equals(DragonTransformation.EFFECT)) player.getAbilities().setFlyingSpeed(0.05F);
			player.getAbilities().mayfly = true;
			player.getAbilities().flying = true;
			player.onUpdateAbilities();
		}
	}

	@Inject(method = "onEffectsRemoved", at = @At("TAIL"))
	private void draci_lektvar$onChickenRemoved(Collection<MobEffectInstance> effects, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player && effects.stream().anyMatch(effect -> effect.getEffect().equals(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT))) self.refreshDimensions();
		if (self instanceof Player && effects.stream().anyMatch(effect -> effect.getEffect().equals(cz.vincik.dracilektvar.DolphinTransformation.EFFECT))) {
			self.refreshDimensions();
			draci_lektvar$dryTicks = 0;
		}
		if (self instanceof Player && effects.stream().anyMatch(effect -> effect.getEffect().equals(cz.vincik.dracilektvar.PandaTransformation.EFFECT))) self.refreshDimensions();
		if (self instanceof Player && effects.stream().anyMatch(effect -> effect.getEffect().equals(ParrotTransformation.EFFECT))) self.refreshDimensions();
		if (self instanceof ServerPlayer player && effects.stream().anyMatch(effect -> effect.getEffect().equals(WitherTransformation.EFFECT) || effect.getEffect().equals(DragonTransformation.EFFECT) || effect.getEffect().equals(ParrotTransformation.EFFECT))) {
			Float previousSpeed = draci_lektvar$oldFlightSpeeds.remove(player);
			if (previousSpeed != null) player.getAbilities().setFlyingSpeed(previousSpeed);
			if (!player.isCreative() && !player.isSpectator() && !player.hasEffect(WitherTransformation.EFFECT) && !player.hasEffect(DragonTransformation.EFFECT) && !player.hasEffect(ParrotTransformation.EFFECT)) {
				player.getAbilities().flying = false;
				player.getAbilities().mayfly = false;
			}
			player.onUpdateAbilities();
		}
		if (self instanceof Player && effects.stream().anyMatch(effect -> effect.getEffect().equals(ChickenTransformation.EFFECT) || effect.getEffect().equals(SpiderTransformation.EFFECT) || effect.getEffect().equals(SmallTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.LargeTransformation.EFFECT) || effect.getEffect().equals(WitherTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.WardenTransformation.EFFECT) || effect.getEffect().equals(cz.vincik.dracilektvar.DragonTransformation.EFFECT))) self.refreshDimensions();
	}

	@Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$climbWalls(CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player player && !player.isSpectator() && player.horizontalCollision && player.hasEffect(SpiderTransformation.EFFECT)) cir.setReturnValue(true);
	}
}
