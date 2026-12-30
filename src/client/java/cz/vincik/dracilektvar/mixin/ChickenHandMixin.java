package cz.vincik.dracilektvar.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.vincik.dracilektvar.ChickenTransformation;
import cz.vincik.dracilektvar.SpiderTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class ChickenHandMixin {
	@Inject(method = {"submitRightHand", "submitLeftHand"}, at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$hideHand(PoseStack pose, SubmitNodeCollector collector, int light, Identifier skin, boolean sleeve, CallbackInfo ci) {
		if (Minecraft.getInstance().player != null && (Minecraft.getInstance().player.hasEffect(ChickenTransformation.EFFECT)
			|| Minecraft.getInstance().player.hasEffect(SpiderTransformation.EFFECT)
			|| Minecraft.getInstance().player.hasEffect(WitherTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.WardenTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.DragonTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.ParrotTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.PandaTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.DolphinTransformation.EFFECT) || Minecraft.getInstance().player.hasEffect(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT))) ci.cancel();
	}
}
