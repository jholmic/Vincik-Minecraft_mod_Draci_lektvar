package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Elephant;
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

public class ElephantRenderer extends EntityRenderer<Elephant, ElephantRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/elephant.png");
    private final ElephantModel model;
    public static class State extends EntityRenderState { float yaw, walk, speed; }
    private static class ElephantModel extends Model<State> {
        private final ModelPart frontLeft, frontRight, backLeft, backRight;
        ElephantModel(ModelPart root) {
            super(root, RenderTypes::entityCutout);
            frontLeft = root.getChild("front_left"); frontRight = root.getChild("front_right");
            backLeft = root.getChild("back_left"); backRight = root.getChild("back_right");
        }
        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            float angle = (float) Math.cos(state.walk * 0.67F) * Math.min(state.speed, 1.0F) * 0.5F;
            frontLeft.xRot = backRight.xRot = angle;
            frontRight.xRot = backLeft.xRot = -angle;
        }
    }
    public ElephantRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.0F;
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-14, -60, -14, 28, 30, 34)
            .texOffs(0, 66).addBox(-12, -58, -31, 24, 22, 18)
            .texOffs(90, 66).addBox(-3.5F, -43, -35, 7, 30, 7)
            .texOffs(120, 66).addBox(-3.5F, -14, -36, 7, 5, 8)
            .texOffs(128, 0).addBox(-17, -62, -27, 4, 25, 17)
            .texOffs(128, 0).addBox(13, -62, -27, 4, 25, 17)
            .texOffs(194, 64).addBox(-10, -39, -38, 3, 3, 11)
            .texOffs(194, 64).addBox(7, -39, -38, 3, 3, 11)
            .texOffs(240, 64).addBox(-12.2F, -52, -28, 0.3F, 2, 2)
            .texOffs(240, 64).addBox(11.9F, -52, -28, 0.3F, 2, 2)
            .texOffs(160, 0).addBox(-1, -51, 20, 2, 2, 13)
            .texOffs(180, 0).addBox(-1, -51, 31, 2, 10, 2), PartPose.ZERO);
        var leg = CubeListBuilder.create().texOffs(168, 0).addBox(-4, 0, -4, 8, 30, 8);
        root.addOrReplaceChild("front_left", leg, PartPose.offset(-9, -30, -8));
        root.addOrReplaceChild("front_right", leg, PartPose.offset(9, -30, -8));
        root.addOrReplaceChild("back_left", leg, PartPose.offset(-9, -30, 14));
        root.addOrReplaceChild("back_right", leg, PartPose.offset(9, -30, 14));
        model = new ElephantModel(LayerDefinition.create(mesh, 256, 128).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Elephant elephant, State state, float partialTick) {
        super.extractRenderState(elephant, state, partialTick);
        state.yaw = elephant.getYRot(partialTick);
        state.walk = elephant.walkAnimation.position(partialTick);
        state.speed = elephant.walkAnimation.speed(partialTick);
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
