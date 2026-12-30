package cz.vincik.dracilektvar.mixin;
import cz.vincik.dracilektvar.client.DraciLektvarClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Camera.class)
public abstract class SniperZoomMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void draci_lektvar$sniperZoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (DraciLektvarClient.sniperZoom) cir.setReturnValue(cir.getReturnValue() * 0.25F);
    }
}
