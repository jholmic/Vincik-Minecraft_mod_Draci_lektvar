package cz.vincik.dracilektvar.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.vincik.dracilektvar.item.SniperRifleItem;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class GunFirstPersonHandsMixin {
    @Shadow private void submitMapHand(PoseStack pose, SubmitNodeCollector nodes, int light, HumanoidArm arm, PlayerRenderState player) { }

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void draci_lektvar$gunHands(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state,
            float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip,
            PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        if (!(state.mainHandItem.getItem() instanceof SniperRifleItem) || !state.offHandItem.isEmpty()
                || player.avatarRenderState == null || player.avatarRenderState.isInvisible || state.isScoping) return;
        if (hand == InteractionHand.OFF_HAND) { ci.cancel(); return; }
        pose.pushPose();
        pose.translate(0.0F, -0.15F, -0.5F);
        submitMapHand(pose, nodes, light, player.avatarRenderState.mainArm, player);
        submitMapHand(pose, nodes, light, player.avatarRenderState.mainArm.getOpposite(), player);
        pose.popPose();
    }
}
