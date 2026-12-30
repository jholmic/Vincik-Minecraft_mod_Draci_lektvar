package cz.vincik.dracilektvar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.Car;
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

public class CarRenderer extends EntityRenderer<Car, CarRenderer.State> {
    private final PlaneModel model;
    private final PlaneModel roof;
    private final PlaneModel wheels;
    private final GlassModel glass;
    public static class State extends EntityRenderState { float yaw; int color; boolean inside; boolean rider; }
    private static class PlaneModel extends Model<State> { PlaneModel(ModelPart root) { super(root, RenderTypes::entityCutout); } }
    private static class GlassModel extends Model<State> { GlassModel(ModelPart root) { super(root, RenderTypes::entityTranslucent); } }
    public CarRenderer(EntityRendererProvider.Context context) {
        super(context); shadowRadius = 1.0F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("car", CubeListBuilder.create()
            .texOffs(0,0).addBox(-18,-18,-30,36,9,60)
            .texOffs(0,76).addBox(-16,-54,-15,3,36,3)
            .texOffs(0,76).addBox(13,-54,-15,3,36,3)
            .texOffs(0,76).addBox(-16,-54,15,3,36,3)
            .texOffs(0,76).addBox(13,-54,15,3,36,3), PartPose.ZERO);
        model = new PlaneModel(LayerDefinition.create(mesh, 256, 256).bakeRoot());
        var roofMesh = new MeshDefinition();
        roofMesh.getRoot().addOrReplaceChild("roof", CubeListBuilder.create()
            .texOffs(0,76).addBox(-16,-57,-15,32,3,33), PartPose.ZERO);
        roof = new PlaneModel(LayerDefinition.create(roofMesh, 256, 256).bakeRoot());
        var wheelMesh = new MeshDefinition();
        var wheelBoxes = CubeListBuilder.create();
        for (int x : new int[]{-23, 18}) for (int z : new int[]{-23, 12}) {
            wheelBoxes.texOffs(0,0).addBox(x,-17,z+2,5,16,10)
                .texOffs(0,0).addBox(x,-15,z,5,12,14);
        }
        wheelMesh.getRoot().addOrReplaceChild("wheels", wheelBoxes, PartPose.ZERO);
        wheels = new PlaneModel(LayerDefinition.create(wheelMesh, 64, 64).bakeRoot());
        var glassMesh = new MeshDefinition();
        glassMesh.getRoot().addOrReplaceChild("windows", CubeListBuilder.create()
            .texOffs(0,0).addBox(-13,-54,-15,26,34,1)
            .texOffs(0,0).addBox(-16,-54,-12,1,34,27)
            .texOffs(0,0).addBox(15,-54,-12,1,34,27)
            .texOffs(0,0).addBox(-13,-54,17,26,34,1), PartPose.ZERO);
        glass = new GlassModel(LayerDefinition.create(glassMesh, 128, 128).bakeRoot());
    }
    @Override public State createRenderState() { return new State(); }
    @Override protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(Car car, float partialTick) {
        return super.getBoundingBoxForCulling(car, partialTick).inflate(3.0);
    }
    @Override public void extractRenderState(Car plane, State state, float partialTick) {
        super.extractRenderState(plane, state, partialTick); state.yaw = plane.getYRot(partialTick); state.color = plane.getCarColor();
        var client = Minecraft.getInstance(); state.rider = client.player != null && client.player.getVehicle() == plane;
        state.inside = state.rider && client.options.getCameraType().isFirstPerson();
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose(); pose.rotateDegrees(Axis.YP,180.0F-state.yaw); pose.scale(-1,-1,1);
        if (!state.inside) {
            Identifier texture = DraciLektvar.id("textures/entity/car_" + DyeColor.byId(state.color).getName() + ".png");
            nodes.submitModel(model,state,pose,texture,state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
            if (!state.rider) nodes.submitModel(roof,state,pose,texture,state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
            nodes.submitModel(wheels,state,pose,DraciLektvar.id("textures/entity/car_wheels.png"),state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
        }
        if (!state.rider || state.inside) nodes.submitModel(glass,state,pose,DraciLektvar.id("textures/entity/airplane_glass.png"),state.lightCoords,OverlayTexture.NO_OVERLAY,state.outlineColor);
        pose.popPose();
        super.submit(state,pose,nodes,camera);
    }
}
