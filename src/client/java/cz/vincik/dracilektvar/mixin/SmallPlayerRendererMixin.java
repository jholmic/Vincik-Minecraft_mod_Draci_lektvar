package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.SmallTransformation;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class SmallPlayerRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void draci_lektvar$smallPlayer(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		if (avatar.hasEffect(SmallTransformation.EFFECT)) state.scale *= SmallTransformation.scale(avatar, partialTick);
		if (avatar.hasEffect(cz.vincik.dracilektvar.LargeTransformation.EFFECT)) state.scale *= cz.vincik.dracilektvar.LargeTransformation.scale(avatar, partialTick);
	}
}
