package cz.vincik.dracilektvar.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Helicopter extends Airplane {
    public Helicopter(EntityType<? extends Airplane> type, Level level) { super(type, level); }

    @Override public void travel(Vec3 input) {
        if (isVehicle() && getControllingPassenger() instanceof Player) {
            Vec3 movement = input.lengthSqr() > 1 ? input.normalize() : input;
            movement = movement.yRot(-getYRot() * Mth.DEG_TO_RAD).scale(0.55);
            setDeltaMovement(movement);
            move(MoverType.SELF, movement);
        } else {
            setNoGravity(false);
            super.travel(input);
        }
    }
}
