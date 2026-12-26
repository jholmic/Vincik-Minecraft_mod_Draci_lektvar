package cz.vincik.dracilektvar.mixin;
import cz.vincik.dracilektvar.SonicAttack;
import cz.vincik.dracilektvar.WardenTransformation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class WardenAttackMixin {
    @Inject(method="startUseItem", at=@At("HEAD"), cancellable=true)
    private void draci_lektvar$sonic(CallbackInfo ci) {
        Minecraft client = (Minecraft)(Object)this;
        if (client.player != null && client.player.getMainHandItem().isEmpty() && client.player.getOffhandItem().isEmpty()
            && client.player.hasEffect(WardenTransformation.EFFECT) && ClientPlayNetworking.canSend(SonicAttack.TYPE)) {
            ClientPlayNetworking.send(SonicAttack.INSTANCE); ci.cancel();
        }
    }
}
