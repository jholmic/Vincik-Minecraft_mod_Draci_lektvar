package cz.vincik.dracilektvar.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(HumanoidArmorLayer.class)
public abstract class WhiteArmorRenderMixin {
    @Unique private static ArmorModelSet<HumanoidModel<HumanoidRenderState>> draciLektvar$models;
    @Shadow private HumanoidModel<HumanoidRenderState> getArmorModel(HumanoidRenderState state, EquipmentSlot slot) { throw new AssertionError(); }
    @Redirect(method = "renderArmorPiece", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;getArmorModel(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/client/model/HumanoidModel;"))
    private HumanoidModel<HumanoidRenderState> draciLektvar$thickerArmor(HumanoidArmorLayer<?, ?, ?> layer,
            HumanoidRenderState state, EquipmentSlot slot, PoseStack pose, SubmitNodeCollector collector,
            ItemStack stack, EquipmentSlot renderedSlot, int light, HumanoidRenderState fullState) {
        if (!stack.is(ModItems.WHITE_HELMET) && !stack.is(ModItems.WHITE_CHESTPLATE)
                && !stack.is(ModItems.WHITE_LEGGINGS) && !stack.is(ModItems.WHITE_BOOTS)) return getArmorModel(state, slot);
        if (draciLektvar$models == null) {
            var meshes = HumanoidModel.createArmorMeshSet(new CubeDeformation(1.0F), new CubeDeformation(0.75F));
            meshes.head().getRoot().getChild("head").addOrReplaceChild("white_collar",
                CubeListBuilder.create().texOffs(0, 16).addBox(-4.5F, 0, -4.5F, 9, 2, 9), PartPose.ZERO);
            draciLektvar$models = meshes.map(mesh -> new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot()));
        }
        return draciLektvar$models.get(slot);
    }
}
