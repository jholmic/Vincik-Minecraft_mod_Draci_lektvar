package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.ShootWitherSkull;
import cz.vincik.dracilektvar.WitherTransformation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class WitherAttackMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$shootSkull(CallbackInfoReturnable<Boolean> cir) {
		Minecraft client = (Minecraft) (Object) this;
		if (client.player != null && client.player.hasEffect(WitherTransformation.EFFECT)
			&& ClientPlayNetworking.canSend(ShootWitherSkull.TYPE)) {
			ClientPlayNetworking.send(ShootWitherSkull.INSTANCE);
			cir.setReturnValue(true);
		}
	}
}
