package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Monkey;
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

public class MonkeyRenderer extends EntityRenderer<Monkey, MonkeyRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/monkey.png");
    private final MonkeyModel model;
    public static class State extends EntityRenderState { float yaw, walk, speed; }
    private static class MonkeyModel extends Model<State> {
        private final ModelPart frontLeft, frontRight, backLeft, backRight;
        MonkeyModel(ModelPart root) {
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
    public MonkeyRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.35F;
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3, -11, -2, 6, 8, 5)
            .texOffs(0, 20).addBox(-3.5F, -17, -4, 7, 6, 6)
            .texOffs(32, 20).addBox(-2.5F, -15, -4.1F, 5, 3, 0.3F)
            .texOffs(50, 20).addBox(-4.5F, -16, -2, 1, 3, 2)
            .texOffs(50, 20).addBox(3.5F, -16, -2, 1, 3, 2)
            .texOffs(60, 20).addBox(-0.7F, -7, 3, 1.4F, 1.4F, 7)
            .texOffs(60, 20).addBox(-0.7F, -10, 8, 1.4F, 4, 1.4F)
            .texOffs(90, 20).addBox(-1.7F, -14.5F, -4.3F, 1, 1, 0.3F)
            .texOffs(90, 20).addBox(0.7F, -14.5F, -4.3F, 1, 1, 0.3F), PartPose.ZERO);
        var leg = CubeListBuilder.create().texOffs(30, 0).addBox(-1, 0, -1, 2, 5, 2);
        var arm = CubeListBuilder.create().texOffs(40, 0).addBox(-1, 0, -1, 2, 7, 2);
        root.addOrReplaceChild("front_left", arm, PartPose.offset(-4, -10, -1));
        root.addOrReplaceChild("front_right", arm, PartPose.offset(4, -10, -1));
        root.addOrReplaceChild("back_left", leg, PartPose.offset(-2, -5, 0));
        root.addOrReplaceChild("back_right", leg, PartPose.offset(2, -5, 0));
        model = new MonkeyModel(LayerDefinition.create(mesh, 128, 128).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Monkey monkey, State state, float partialTick) {
        super.extractRenderState(monkey, state, partialTick);
        state.yaw = monkey.getYRot(partialTick);
        state.walk = monkey.walkAnimation.position(partialTick);
        state.speed = monkey.walkAnimation.speed(partialTick);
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

