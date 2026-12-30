package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Tiger;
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

public class TigerRenderer extends EntityRenderer<Tiger, TigerRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/tiger.png");
    private final Model<State> model;
    public static class State extends EntityRenderState { float yaw; }
    public TigerRenderer(EntityRendererProvider.Context context) {
        super(context); shadowRadius = 0.55F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("lion", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5, -12, -6, 10, 8, 17)
            .texOffs(0, 0).addBox(-5, -14, -12, 10, 9, 8)
            .texOffs(0, 0).addBox(-4, -14, -16, 8, 7, 5)
            .texOffs(0, 0).addBox(-3, -10, -18, 6, 3, 3)
            .texOffs(0, 0).addBox(-5, -5, -5, 3, 5, 3)
            .texOffs(0, 0).addBox(2, -5, -5, 3, 5, 3)
            .texOffs(0, 0).addBox(-5, -5, 7, 3, 5, 3)
            .texOffs(0, 0).addBox(2, -5, 7, 3, 5, 3)
            .texOffs(0, 0).addBox(-1, -12, 10, 2, 2, 8)
            .texOffs(0, 56).addBox(-1.5F, -12.5F, 16, 3, 3, 3)
            .texOffs(0, 56).addBox(-3.2F, -12, -16.2F, 1, 1, 0.3F)
            .texOffs(0, 56).addBox(2.2F, -12, -16.2F, 1, 1, 0.3F)
            .texOffs(0, 56).addBox(-1, -9.5F, -18.2F, 2, 1, 0.3F), PartPose.ZERO);
        model = new Model<>(LayerDefinition.create(mesh, 64, 64).bakeRoot(), RenderTypes::entityCutout) {};
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Tiger lion, State state, float partialTick) {
        super.extractRenderState(lion, state, partialTick); state.yaw = lion.getYRot(partialTick);
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose(); pose.rotateDegrees(Axis.YP, 180.0F - state.yaw); pose.scale(-1.4F, -2.0F, 1.4F);
        nodes.submitModel(model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose(); super.submit(state, pose, nodes, camera);
    }
}