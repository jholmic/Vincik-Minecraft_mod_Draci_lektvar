package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.WhiteSealTransformation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class WhiteSealSwimmingMixin {
    @Inject(method = "travelInWater", at = @At("HEAD"), cancellable = true)
    private void draciLektvar$swim(Vec3 input, double gravity, boolean falling, double waterMovement, CallbackInfo ci) {
        LivingEntity living = (LivingEntity)(Object)this;
        if (!(living instanceof Player player) || !player.hasEffect(WhiteSealTransformation.EFFECT)
                || !player.isInWater() || !player.isEffectiveAi()) return;
        Vec3 look = player.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        double vertical = input.y + (player.isJumping() ? 1.0 : 0.0) - (player.isShiftKeyDown() ? 1.0 : 0.0);
        Vec3 direction = look.scale(input.z).add(side.scale(input.x)).add(0, vertical, 0);
        if (direction.lengthSqr() > 0.0001) {
            player.setDeltaMovement(direction.normalize().scale(1.6));
            player.move(MoverType.SELF, player.getDeltaMovement());
        }
        player.setDeltaMovement(Vec3.ZERO);
        ci.cancel();
    }
}