package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Zebra;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class ZebraRenderer extends EntityRenderer<Zebra, ZebraRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/zebra.png");
    private final ZebraModel model;
    public static class State extends EntityRenderState { float yaw, walk, speed; }
    private static class ZebraModel extends Model<State> {
        private final ModelPart frontLeft, frontRight, backLeft, backRight;
        ZebraModel(ModelPart root) {
            super(root, RenderTypes::entityCutout);
            frontLeft = root.getChild("front_left"); frontRight = root.getChild("front_right");
            backLeft = root.getChild("back_left"); backRight = root.getChild("back_right");
        }
        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            float angle = (float) Math.cos(state.walk * 0.67F) * Math.min(state.speed, 1.0F) * 0.75F;
            frontLeft.xRot = backRight.xRot = angle;
            frontRight.xRot = backLeft.xRot = -angle;
        }
    }
    public ZebraRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.55F;
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5, -17, -8, 10, 9, 18)
            .texOffs(56, 0).addBox(-3, -23, -10, 6, 12, 6)
            .texOffs(0, 48).addBox(-4, -25, -16, 8, 8, 7)
            .texOffs(90, 20).addBox(-3, -21, -19, 6, 4, 4)
            .texOffs(92, 0).addBox(-1, -25, -9, 2, 8, 6)
            .texOffs(32, 48).addBox(-3, -28, -15, 2, 4, 2)
            .texOffs(32, 48).addBox(1, -28, -15, 2, 4, 2)
            .texOffs(108, 8).addBox(-1, -16, 10, 2, 2, 8)
            .texOffs(108, 19).addBox(-1, -16, 16, 2, 5, 2)
            .texOffs(112, 30).addBox(-3.1F, -22, -19.1F, 6.2F, 3, 0.2F)
            .texOffs(112, 38).addBox(-4.15F, -23.5F, -15F, 0.3F, 2, 2)
            .texOffs(112, 38).addBox(3.85F, -23.5F, -15F, 0.3F, 2, 2), PartPose.ZERO);
        var leg = CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0, -1.5F, 3, 9, 3)
            .texOffs(28, 32).addBox(-1.6F, 7, -1.6F, 3.2F, 2, 3.2F);
        root.addOrReplaceChild("front_left", leg, PartPose.offset(-3, -9, -6));
        root.addOrReplaceChild("front_right", leg, PartPose.offset(3, -9, -6));
        root.addOrReplaceChild("back_left", leg, PartPose.offset(-3, -9, 8));
        root.addOrReplaceChild("back_right", leg, PartPose.offset(3, -9, 8));
        model = new ZebraModel(LayerDefinition.create(mesh, 128, 64).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Zebra zebra, State state, float partialTick) {
        super.extractRenderState(zebra, state, partialTick);
        state.yaw = zebra.getYRot(partialTick);
        state.walk = zebra.walkAnimation.position(partialTick);
        state.speed = zebra.walkAnimation.speed(partialTick);
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 180.0F - state.yaw);
        pose.scale(-1.0F, -1.0F, 1.0F);
        nodes.submitModel(model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }
}
