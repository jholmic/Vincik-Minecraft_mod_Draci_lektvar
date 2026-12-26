package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EyeOfEnder.class)
public abstract class FireEyeSurvivalMixin {
    @Shadow private boolean surviveAfterDeath;

    @Inject(method = "tick", at = @At("HEAD"))
    private void draciLektvarKeepFireEye(CallbackInfo ci) {
        if (((EyeOfEnder) (Object) this).getItem().is(ModItems.FIRE_EYE)) {
            surviveAfterDeath = true;
        }
    }
}
