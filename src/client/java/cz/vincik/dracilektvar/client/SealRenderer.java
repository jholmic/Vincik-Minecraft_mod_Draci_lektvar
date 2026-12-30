package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Seal;
import net.minecraft.client.model.Model;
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

public class SealRenderer extends EntityRenderer<Seal, SealRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/seal.png");
    private final Model<State> model;
    public static class State extends EntityRenderState { float yaw; }
    public SealRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.55F;
        model = createSealModel();
    }
    public static Model<State> createSealModel() {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6, -7, -10, 12, 8, 20)
            .texOffs(0, 28).addBox(-5, -6, -15, 10, 7, 7)
            .texOffs(34, 28).addBox(-3, -4, -18, 6, 4, 3)
            .texOffs(0, 42).addBox(-11, -2, -8, 6, 2, 8)
            .texOffs(0, 42).addBox(5, -2, -8, 6, 2, 8)
            .texOffs(28, 42).addBox(-8, -2, 9, 8, 2, 7)
            .texOffs(28, 42).addBox(0, -2, 9, 8, 2, 7)
            .texOffs(0, 0).addBox(-5.5F, 0.95F, -9.5F, 11.0F, 0.3F, 19.0F)
            .texOffs(0, 56).addBox(-1.0F, -3.2F, -18.2F, 2.0F, 1.0F, 0.25F)
            .texOffs(55, 28).addBox(-5.1F, -5, -15.1F, 2, 2, 1)
            .texOffs(55, 28).addBox(3.1F, -5, -15.1F, 2, 2, 1)
            .texOffs(0, 56).addBox(-7.0F, -3.2F, -17.5F, 4.0F, 0.12F, 0.12F)
            .texOffs(0, 56).addBox(-7.0F, -3.6F, -16.9F, 4.0F, 0.12F, 0.12F)
            .texOffs(0, 56).addBox(-7.0F, -4.0F, -16.3F, 4.0F, 0.12F, 0.12F)
            .texOffs(0, 56).addBox(3.0F, -3.2F, -17.5F, 4.0F, 0.12F, 0.12F)
            .texOffs(0, 56).addBox(3.0F, -3.6F, -16.9F, 4.0F, 0.12F, 0.12F)
            .texOffs(0, 56).addBox(3.0F, -4.0F, -16.3F, 4.0F, 0.12F, 0.12F), PartPose.ZERO);
        return new Model<>(LayerDefinition.create(mesh, 64, 64).bakeRoot(), RenderTypes::entityCutout) {};
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Seal seal, State state, float partialTick) {
        super.extractRenderState(seal, state, partialTick);
        state.yaw = seal.getYRot(partialTick);
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 180.0F - state.yaw);
        pose.scale(-0.83F, -1.62F, 1.0F);
        nodes.submitModel(model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }
}
