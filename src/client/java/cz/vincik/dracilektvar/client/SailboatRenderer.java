package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Sailboat;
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

public class SailboatRenderer extends EntityRenderer<Sailboat, SailboatRenderer.State> {
    private static final Identifier TEXTURE = DraciLektvar.id("textures/entity/sailboat.png");
    private final SailModel model;
    public static class State extends EntityRenderState { float yaw; }
    private static class SailModel extends Model<State> { SailModel(ModelPart root) { super(root, RenderTypes::entityCutout); } }
    public SailboatRenderer(EntityRendererProvider.Context context) {
        super(context); shadowRadius = 1.4F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("boat", CubeListBuilder.create()
            .texOffs(0,0).addBox(-24,-10,-28,48,6,56)
            .texOffs(0,0).addBox(-18,-10,-34,36,6,68)
            .texOffs(0,0).addBox(-10,-10,-40,20,6,80)
            .texOffs(0,0).addBox(-24,-21,-28,4,12,56)
            .texOffs(0,0).addBox(20,-21,-28,4,12,56)
            .texOffs(0,0).addBox(-18,-21,-34,4,12,6)
            .texOffs(0,0).addBox(14,-21,-34,4,12,6)
            .texOffs(0,0).addBox(-18,-21,28,4,12,6)
            .texOffs(0,0).addBox(14,-21,28,4,12,6)
            .texOffs(0,0).addBox(-10,-21,-40,20,12,6)
            .texOffs(0,0).addBox(-10,-21,34,20,12,6)
            .texOffs(0,92).addBox(-2,-69,-2,4,64,4)
            .texOffs(32,92).addBox(-29,-65,-1,58,43,2)
            .texOffs(0,92).addBox(-30,-23,-2,60,3,4), PartPose.ZERO);
        model = new SailModel(LayerDefinition.create(mesh, 256, 256).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(Sailboat boat, State state, float partialTick) { super.extractRenderState(boat, state, partialTick); state.yaw = boat.getYRot(partialTick); }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose(); pose.rotateDegrees(Axis.YP,180.0F-state.yaw); pose.scale(-1,-1,1);
        nodes.submitModel(model,state,pose,TEXTURE,state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
        pose.popPose(); super.submit(state,pose,nodes,camera);
    }
}
