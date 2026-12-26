package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.entity.FireDragon;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class DragonCameraMixin {
	@Shadow private Entity entity;
	@Shadow protected abstract void setPosition(Vec3 position);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void draci_lektvar$dragonView(float partialTick, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.getCameraType().isFirstPerson() && this.entity instanceof Player player
			&& player.getVehicle() instanceof FireDragon dragon && dragon.getControllingPassenger() == player) {
			this.setPosition(dragon.getRiderViewPoint(partialTick));
		}
	}
}
