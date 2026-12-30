package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.entity.ModEntities;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTnt.class)
public abstract class StrongTntMixin {
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void draci_lektvar$twentyExplosions(CallbackInfo ci) {
        PrimedTnt tnt = (PrimedTnt) (Object) this;
        if (!tnt.getBlockState().is(ModEntities.STRONG_TNT)) return;
        ci.cancel();
        for (int i = 0; i < 20; i++) tnt.level().explode(tnt, tnt.getX(), tnt.getY(), tnt.getZ(), 4.0F, Level.ExplosionInteraction.TNT);
    }
}
