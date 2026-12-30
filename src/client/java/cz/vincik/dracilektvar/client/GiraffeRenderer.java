package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Giraffe;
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

public class GiraffeRenderer extends EntityRenderer<Giraffe, GiraffeRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/giraffe.png");
    private final GiraffeModel model;
    public static class State extends EntityRenderState { float yaw, walk, speed; }
    private static class GiraffeModel extends Model<State> {
        private final ModelPart frontLeft, frontRight, backLeft, backRight;
        GiraffeModel(ModelPart root) {
            super(root, RenderTypes::entityCutout);
            frontLeft = root.getChild("front_left"); frontRight = root.getChild("front_right");
            backLeft = root.getChild("back_left"); backRight = root.getChild("back_right");
        }
        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            float angle = (float) Math.cos(state.walk * 0.67F) * Math.min(state.speed, 1.0F) * 0.65F;
            frontLeft.xRot = backRight.xRot = angle;
            frontRight.xRot = backLeft.xRot = -angle;
        }
    }
    public GiraffeRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.75F;
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7, -39, -10, 14, 14, 23)
            .texOffs(0, 40).addBox(-4, -70, -10, 8, 38, 8)
            .texOffs(40, 40).addBox(-5, -74, -17, 10, 9, 9)
            .texOffs(80, 40).addBox(-4, -69, -21, 8, 4, 5)
            .texOffs(104, 0).addBox(-6, -73, -13, 3, 2, 4)
            .texOffs(104, 0).addBox(3, -73, -13, 3, 2, 4)
            .texOffs(108, 12).addBox(-3, -78, -13, 2, 5, 2)
            .texOffs(108, 12).addBox(1, -78, -13, 2, 5, 2)
            .texOffs(110, 22).addBox(-1, -38, 13, 2, 2, 9)
            .texOffs(110, 33).addBox(-1, -38, 20, 2, 7, 2)
            .texOffs(110, 48).addBox(-5.15F, -71.5F, -15.5F, 0.3F, 2, 2)
            .texOffs(110, 48).addBox(4.85F, -71.5F, -15.5F, 0.3F, 2, 2), PartPose.ZERO);
        var leg = CubeListBuilder.create().texOffs(72, 0).addBox(-2, 0, -2, 4, 25, 4)
            .texOffs(90, 0).addBox(-2.2F, 22, -2.2F, 4.4F, 3, 4.4F);
        root.addOrReplaceChild("front_left", leg, PartPose.offset(-4.5F, -25, -7));
        root.addOrReplaceChild("front_right", leg, PartPose.offset(4.5F, -25, -7));
        root.addOrReplaceChild("back_left", leg, PartPose.offset(-4.5F, -25, 10));
        root.addOrReplaceChild("back_right", leg, PartPose.offset(4.5F, -25, 10));
        model = new GiraffeModel(LayerDefinition.create(mesh, 128, 128).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Giraffe giraffe, State state, float partialTick) {
        super.extractRenderState(giraffe, state, partialTick);
        state.yaw = giraffe.getYRot(partialTick);
        state.walk = giraffe.walkAnimation.position(partialTick);
        state.speed = giraffe.walkAnimation.speed(partialTick);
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
