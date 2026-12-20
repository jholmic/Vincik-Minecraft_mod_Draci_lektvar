package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.FireDragon;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Draws the Fire Dragon with Minecraft's own Ender Dragon model (FIREDRAGON.bbmodel is that model with a new texture),
 * using the red Fire Dragon texture and shrunk to the dragon's current size.
 */
public class FireDragonRenderer extends EntityRenderer<FireDragon, FireDragonRenderState> {
	private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/fire_dragon.png");
	private final EnderDragonModel model;

	public FireDragonRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 2.0F;
		this.model = new EnderDragonModel(context.bakeLayer(ModelLayers.ENDER_DRAGON));
	}

	@Override
	public FireDragonRenderState createRenderState() {
		return new FireDragonRenderState();
	}

	@Override
	public void extractRenderState(final FireDragon dragon, final FireDragonRenderState state, final float partialTicks) {
		super.extractRenderState(dragon, state, partialTicks);
		state.flapTime = Mth.lerp(partialTicks, dragon.oFlapTime, dragon.flapTime);
		state.deathTime = 0.0F;
		state.hasRedOverlay = dragon.hurtTime > 0 || dragon.deathTime > 0;
		state.beamOffset = null;
		state.isLandingOrTakingOff = false;
		state.isSitting = dragon.isInSittingPose() || dragon.onGround();
		state.distanceToEgg = 0.0;
		state.partialTicks = partialTicks;
		state.flightHistory.copyFrom(dragon.flightHistory);
		state.dragonScale = dragon.getScale();
		state.saddled = dragon.isSaddled();
	}

	@Override
	public void submit(final FireDragonRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector,
		final CameraRenderState camera) {
		poseStack.pushPose();
		// same steps as the vanilla Ender Dragon renderer, plus the size
		poseStack.scale(state.dragonScale, state.dragonScale, state.dragonScale);
		float yr = state.getHistoricalPos(7).yRot();
		float tilt = (float) (state.getHistoricalPos(5).y() - state.getHistoricalPos(10).y()) / state.dragonScale;
		poseStack.rotateDegrees(Axis.YP, -yr);
		poseStack.rotateDegrees(Axis.XP, Math.clamp(tilt * 10.0F, -30.0F, 30.0F));
		poseStack.translate(0.0F, 0.0F, 1.0F);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.501F, 0.0F);
		int overlay = OverlayTexture.pack(0.0F, state.hasRedOverlay);
		submitNodeCollector.submitModel(this.model, state, poseStack, TEXTURE, state.lightCoords, overlay, state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, camera);
	}
}
