package cz.vincik.dracilektvar.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.ChickenTransformation;
import cz.vincik.dracilektvar.SpiderTransformation;
import cz.vincik.dracilektvar.WitherTransformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.monster.wither.WitherBossModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class ChickenPlayerRendererMixin {
	@Unique private static net.minecraft.client.model.Model<cz.vincik.dracilektvar.client.SealRenderer.State> draci_lektvar$whiteSeal;
	@Unique private static net.minecraft.client.model.animal.dolphin.DolphinModel draci_lektvar$dolphin;
	@Unique private static net.minecraft.client.model.animal.panda.PandaModel draci_lektvar$panda;
	@Unique private static net.minecraft.client.model.animal.parrot.ParrotModel draci_lektvar$parrot;
	@Unique private static net.minecraft.client.model.monster.dragon.EnderDragonModel draci_lektvar$dragon;
	@Unique private static net.minecraft.client.model.monster.warden.WardenModel draci_lektvar$warden; @Unique private static AdultChickenModel draci_lektvar$chicken;
	@Unique private static SpiderModel draci_lektvar$spider;
	@Unique private static WitherBossModel draci_lektvar$wither;
	@Unique private static final Identifier draci_lektvar$texture = Identifier.withDefaultNamespace("textures/entity/chicken/chicken_temperate.png");
	@Unique private static final Identifier draci_lektvar$spiderTexture = Identifier.withDefaultNamespace("textures/entity/spider/spider.png");
	@Unique private static final Identifier draci_lektvar$spiderEyes = Identifier.withDefaultNamespace("textures/entity/spider/spider_eyes.png");
	@Unique private static final Identifier draci_lektvar$witherTexture = Identifier.withDefaultNamespace("textures/entity/wither/wither.png");

	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
	private void draci_lektvar$renderChicken(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		if (!(state instanceof AvatarRenderState avatar) || Minecraft.getInstance().level == null
			|| !(Minecraft.getInstance().level.getEntity(avatar.id) instanceof LivingEntity player)) return;
		boolean spiderForm = player.hasEffect(SpiderTransformation.EFFECT);
		boolean witherForm = player.hasEffect(WitherTransformation.EFFECT);
		boolean wardenForm = player.hasEffect(cz.vincik.dracilektvar.WardenTransformation.EFFECT);
		boolean dragonForm = player.hasEffect(cz.vincik.dracilektvar.DragonTransformation.EFFECT);
		boolean parrotForm = player.hasEffect(cz.vincik.dracilektvar.ParrotTransformation.EFFECT);
		boolean pandaForm = player.hasEffect(cz.vincik.dracilektvar.PandaTransformation.EFFECT);
		boolean whiteSealForm = player.hasEffect(cz.vincik.dracilektvar.WhiteSealTransformation.EFFECT);
		boolean dolphinForm = player.hasEffect(cz.vincik.dracilektvar.DolphinTransformation.EFFECT);
		if (!whiteSealForm && !dolphinForm && !pandaForm && !parrotForm && !dragonForm && !wardenForm && !witherForm && !spiderForm && !player.hasEffect(ChickenTransformation.EFFECT)) return;
		ci.cancel();
		if (state.isInvisibleToPlayer) return;
        if (whiteSealForm) {
            if (draci_lektvar$whiteSeal == null) draci_lektvar$whiteSeal = cz.vincik.dracilektvar.client.SealRenderer.createSealModel();
            var seal = new cz.vincik.dracilektvar.client.SealRenderer.State();
            pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot); pose.scale(-0.747F, -1.458F, 0.9F);
            collector.submitModel(draci_lektvar$whiteSeal, seal, pose, Identifier.fromNamespaceAndPath("draci_lektvar", "textures/entity/white_seal.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
            pose.popPose(); return;
        }
		if (dolphinForm) {
			if (draci_lektvar$dolphin == null) draci_lektvar$dolphin = new net.minecraft.client.model.animal.dolphin.DolphinModel(net.minecraft.client.model.animal.dolphin.DolphinModel.createBodyLayer().bakeRoot());
			var dolphin = new net.minecraft.client.renderer.entity.state.DolphinRenderState();
			dolphin.ageInTicks = state.ageInTicks; dolphin.yRot = state.yRot; dolphin.xRot = state.xRot; dolphin.bodyRot = state.bodyRot;
			dolphin.isMoving = player.getDeltaMovement().lengthSqr() > 0.0001;
			pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot); pose.scale(-1.0F, -1.0F, 1.0F); pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$dolphin, dolphin, pose, Identifier.withDefaultNamespace("textures/entity/dolphin/dolphin.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			pose.popPose(); return;
		}
		if (pandaForm) {
			if (draci_lektvar$panda == null) draci_lektvar$panda = new net.minecraft.client.model.animal.panda.PandaModel(net.minecraft.client.model.animal.panda.PandaModel.createBodyLayer().bakeRoot());
			var panda = new net.minecraft.client.renderer.entity.state.PandaRenderState();
			panda.ageInTicks = state.ageInTicks; panda.yRot = state.yRot; panda.xRot = state.xRot; panda.bodyRot = state.bodyRot;
			panda.walkAnimationPos = state.walkAnimationPos; panda.walkAnimationSpeed = state.walkAnimationSpeed;
			pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot); pose.scale(-1.0F, -1.0F, 1.0F); pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$panda, panda, pose, Identifier.withDefaultNamespace("textures/entity/panda/panda.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			pose.popPose(); return;
		}
		if (parrotForm) {
			if (draci_lektvar$parrot == null) draci_lektvar$parrot = new net.minecraft.client.model.animal.parrot.ParrotModel(net.minecraft.client.model.animal.parrot.ParrotModel.createBodyLayer().bakeRoot());
			var parrot = new net.minecraft.client.renderer.entity.state.ParrotRenderState();
			parrot.ageInTicks = state.ageInTicks;
			parrot.yRot = state.yRot; parrot.xRot = state.xRot; parrot.bodyRot = state.bodyRot;
			parrot.walkAnimationPos = state.walkAnimationPos; parrot.walkAnimationSpeed = state.walkAnimationSpeed;
			parrot.pose = player.onGround() ? net.minecraft.client.model.animal.parrot.ParrotModel.Pose.STANDING : net.minecraft.client.model.animal.parrot.ParrotModel.Pose.FLYING;
			parrot.flapAngle = player.onGround() ? 0.0F : (float) Math.sin(state.ageInTicks * 0.4F) * 0.8F;
			pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot); pose.scale(-1.0F, -1.0F, 1.0F); pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$parrot, parrot, pose, Identifier.withDefaultNamespace("textures/entity/parrot/parrot_red_blue.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			pose.popPose(); return;
		}
		if (dragonForm) {
			if (draci_lektvar$dragon == null) draci_lektvar$dragon = new net.minecraft.client.model.monster.dragon.EnderDragonModel(net.minecraft.client.model.monster.dragon.EnderDragonModel.createBodyLayer().bakeRoot());
			var dragon = new net.minecraft.client.renderer.entity.state.EnderDragonRenderState();
			dragon.flapTime = state.ageInTicks * 0.12F;
			dragon.isSitting = player.onGround();
			dragon.lightCoords = state.lightCoords;
			for (int i = 0; i < 64; i++) dragon.flightHistory.record(player.getY(), state.bodyRot + 180.0F);
			pose.pushPose();
			pose.scale(0.35F, 0.35F, 0.35F);
			pose.rotateDegrees(Axis.YP, -state.bodyRot - 180.0F);
			pose.translate(0.0F, 0.0F, 1.0F);
			pose.scale(-1.0F, -1.0F, 1.0F);
			pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$dragon, dragon, pose, Identifier.fromNamespaceAndPath("draci_lektvar", "textures/entity/fire_dragon.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			pose.popPose();
			return;
		}
		if (wardenForm) {
            if (draci_lektvar$warden == null) draci_lektvar$warden = new net.minecraft.client.model.monster.warden.WardenModel(net.minecraft.client.model.monster.warden.WardenModel.createBodyLayer().bakeRoot());
            var warden = new net.minecraft.client.renderer.entity.state.WardenRenderState();
            warden.ageInTicks = state.ageInTicks; warden.yRot = state.yRot; warden.xRot = state.xRot; warden.bodyRot = state.bodyRot;
            warden.walkAnimationPos = state.walkAnimationPos; warden.walkAnimationSpeed = state.walkAnimationSpeed;
            pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot); pose.scale(-1.0F, -1.0F, 1.0F); pose.translate(0.0F, -1.501F, 0.0F);
            collector.submitModel(draci_lektvar$warden, warden, pose, Identifier.withDefaultNamespace("textures/entity/warden/warden.png"), state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
            pose.popPose(); return;
        }
        if (witherForm) {
			if (draci_lektvar$wither == null) draci_lektvar$wither = new WitherBossModel(WitherBossModel.createBodyLayer(new CubeDeformation(0.0F)).bakeRoot());
			WitherRenderState wither = new WitherRenderState();
			wither.ageInTicks = state.ageInTicks;
			wither.yRot = state.yRot;
			wither.xRot = state.xRot;
			wither.bodyRot = state.bodyRot;
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
			pose.scale(-1.0F, -1.0F, 1.0F);
			pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$wither, wither, pose, draci_lektvar$witherTexture,
				state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			pose.popPose();
			return;
		}
		if (spiderForm) {
			if (draci_lektvar$spider == null) draci_lektvar$spider = new SpiderModel(SpiderModel.createSpiderBodyLayer().bakeRoot());
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
			pose.scale(-1.0F, -1.0F, 1.0F);
			pose.translate(0.0F, -1.501F, 0.0F);
			collector.submitModel(draci_lektvar$spider, state, pose, draci_lektvar$spiderTexture,
				state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
			collector.submitModel(draci_lektvar$spider, state, pose, RenderTypes.eyes(draci_lektvar$spiderEyes),
				state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
			pose.popPose();
			return;
		}
		if (draci_lektvar$chicken == null) draci_lektvar$chicken = new AdultChickenModel(AdultChickenModel.createBodyLayer().bakeRoot());
		ChickenRenderState chicken = new ChickenRenderState();
		chicken.walkAnimationPos = state.walkAnimationPos;
		chicken.walkAnimationSpeed = state.walkAnimationSpeed;
		chicken.ageInTicks = state.ageInTicks;
		chicken.yRot = state.yRot;
		chicken.xRot = state.xRot;
		pose.pushPose();
		pose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
		pose.scale(-1.0F, -1.0F, 1.0F);
		pose.translate(0.0F, -1.501F, 0.0F);
		collector.submitModel(draci_lektvar$chicken, chicken, pose, draci_lektvar$texture,
			state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
		pose.popPose();
	}
}
