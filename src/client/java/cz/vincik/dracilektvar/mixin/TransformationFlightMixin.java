package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.DragonTransformation;
import cz.vincik.dracilektvar.ParrotTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import cz.vincik.dracilektvar.StartTransformationFlight;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class TransformationFlightMixin {
	@Inject(method = "aiStep", at = @At("TAIL"))
	private void draci_lektvar$takeOffWithJump(CallbackInfo ci) {
		LocalPlayer player = (LocalPlayer) (Object) this;
		if (!(player.hasEffect(DragonTransformation.EFFECT) || player.hasEffect(WitherTransformation.EFFECT)
			|| player.hasEffect(ParrotTransformation.EFFECT)) || player.isPassenger()
			|| !Minecraft.getInstance().options.keyJump.isDown()) return;
		var abilities = player.getAbilities();
		if (!abilities.flying && !player.isSpectator()) {
			abilities.mayfly = true;
			if (player.onGround()) {
				player.jumpFromGround();
				player.setOnGround(false);
			}
			abilities.flying = true;
			if (ClientPlayNetworking.canSend(StartTransformationFlight.TYPE)) ClientPlayNetworking.send(StartTransformationFlight.INSTANCE);
			player.onUpdateAbilities();
		}
	}
}
