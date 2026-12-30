package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Airplane;
import net.minecraft.client.Minecraft;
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
import net.minecraft.world.item.DyeColor;

public class AirplaneRenderer extends EntityRenderer<Airplane, AirplaneRenderer.State> {
    private final PlaneModel model;
    private final PlaneModel roof;
    private final GlassModel glass;
    public static class State extends EntityRenderState { float yaw; int color; boolean inside; boolean rider; }
    private static class PlaneModel extends Model<State> { PlaneModel(ModelPart root) { super(root, RenderTypes::entityCutout); } }
    private static class GlassModel extends Model<State> { GlassModel(ModelPart root) { super(root, RenderTypes::entityTranslucent); } }
    public AirplaneRenderer(EntityRendererProvider.Context context) {
        super(context); shadowRadius = 1.0F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("plane", CubeListBuilder.create()
            .texOffs(0,0).addBox(-9,-12,-23,18,10,46)
            .texOffs(0,64).addBox(-36,-9,-7,72,3,16)
            .texOffs(0,90).addBox(-16,-11,16,32,2,9)
            .texOffs(80,90).addBox(-1,-23,17,2,13,9)
            .texOffs(0,110).addBox(-7,-16,-24,14,4,8)
            .texOffs(0,110).addBox(-2,-22,-25,4,21,2)
            .texOffs(0,110).addBox(-10,-13,-25,20,3,2)
            .texOffs(0,110).addBox(-11,-46,-13,2,34,2)
            .texOffs(0,110).addBox(9,-46,-13,2,34,2)
            .texOffs(0,110).addBox(-11,-46,11,2,34,2)
            .texOffs(0,110).addBox(9,-46,11,2,34,2)
            .texOffs(110,110).addBox(-8,-2,-13,4,4,6)
            .texOffs(110,110).addBox(4,-2,-13,4,4,6), PartPose.ZERO);
        model = new PlaneModel(LayerDefinition.create(mesh, 256, 256).bakeRoot());
        var roofMesh = new MeshDefinition();
        roofMesh.getRoot().addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0,110)
            .addBox(-11,-49,-13,22,3,26), PartPose.ZERO);
        roof = new PlaneModel(LayerDefinition.create(roofMesh, 256, 256).bakeRoot());
        var glassMesh = new MeshDefinition();
        glassMesh.getRoot().addOrReplaceChild("cockpit", CubeListBuilder.create()
            .texOffs(0,0).addBox(-9,-46,-12,18,33,1)
            .texOffs(0,0).addBox(-11,-46,-11,1,33,22)
            .texOffs(0,0).addBox(10,-46,-11,1,33,22)
            .texOffs(0,0).addBox(-9,-46,11,18,33,1), PartPose.ZERO);
        glass = new GlassModel(LayerDefinition.create(glassMesh, 128, 128).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(Airplane plane, float partialTick) {
        return super.getBoundingBoxForCulling(plane, partialTick).inflate(3.0);
    }
    @Override public void extractRenderState(Airplane plane, State state, float partialTick) {
        super.extractRenderState(plane, state, partialTick); state.yaw = plane.getYRot(partialTick); state.color = plane.getPlaneColor();
        var client = Minecraft.getInstance(); state.rider = client.player != null && client.player.getVehicle() == plane;
        state.inside = state.rider && client.options.getCameraType().isFirstPerson();
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose(); pose.rotateDegrees(Axis.YP,180.0F-state.yaw); pose.scale(-1,-1,1);
        if (!state.inside) {
            Identifier texture = DraciLektvar.id("textures/entity/airplane_" + DyeColor.byId(state.color).getName() + ".png");
            nodes.submitModel(model,state,pose,texture,state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
            if (!state.rider) nodes.submitModel(roof,state,pose,texture,state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
        }
        if (!state.rider || state.inside) nodes.submitModel(glass,state,pose,DraciLektvar.id("textures/entity/airplane_glass.png"),state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
        pose.popPose();
        super.submit(state,pose,nodes,camera);
    }
}
