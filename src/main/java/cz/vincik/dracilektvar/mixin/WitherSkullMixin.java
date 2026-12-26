package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.WitherTransformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin {
	@Shadow protected abstract void onHitEntity(EntityHitResult result);
	@Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$playerSkullHit(HitResult result, CallbackInfo ci) {
		WitherSkull skull = (WitherSkull) (Object) this;
		if (skull.level() instanceof ServerLevel && skull.getOwner() instanceof Player player
			&& player.hasEffect(WitherTransformation.EFFECT)) {
			if (result instanceof EntityHitResult hit) this.onHitEntity(hit);
            skull.level().explode(skull, skull.getX(), skull.getY(), skull.getZ(), 1.5F, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
			skull.discard();
			ci.cancel();
		}
	}
	@Inject(method = "onHitEntity", at = @At("TAIL"))
	private void draci_lektvar$witherEffect(EntityHitResult hit, CallbackInfo ci) {
		WitherSkull skull = (WitherSkull) (Object) this;
		if (skull.level() instanceof ServerLevel && skull.getOwner() instanceof Player player
			&& player.hasEffect(WitherTransformation.EFFECT) && hit.getEntity() instanceof LivingEntity victim && victim.isAlive()) {
			victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1), player);
		}
	}
}
