package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;

/** Uses the ordinary boat controls and flotation, with a higher cruising speed. */
public class Sailboat extends Boat {
    public Sailboat(EntityType<? extends Sailboat> type, Level level) { super(type, level, () -> ModItems.SAILBOAT); }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        int index = getPassengers().indexOf(passenger);
        return new Vec3(0, 0.95, index <= 0 ? 1.25 : -1.25).yRot(-getYRot() * ((float)Math.PI / 180.0F));
    }
    @Override public void tick() {
        super.tick();
        keepDeckAboveWater();
        if (isInWater() && getControllingPassenger() != null && (getPaddleState(0) || getPaddleState(1))) {
            var velocity = getDeltaMovement();
            double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            if (horizontal > 0.01 && horizontal < 0.6) setDeltaMovement(velocity.x * 1.10, velocity.y, velocity.z * 1.10);
        }
    }
    /** Keep the hull at the local water surface instead of allowing water through the deck. */
    private void keepDeckAboveWater() {
        int x = net.minecraft.util.Mth.floor(getX());
        int z = net.minecraft.util.Mth.floor(getZ());
        int baseY = net.minecraft.util.Mth.floor(getY());
        double surface = Double.NaN;
        for (int y = baseY - 2; y <= baseY + 3; y++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!level().isLoaded(pos)) return;
            var fluid = level().getFluidState(pos);
            if (fluid.is(FluidTags.WATER) && !level().getFluidState(pos.above()).is(FluidTags.WATER)) {
                double candidate = y + fluid.getHeight(level(), pos);
                if (Math.abs(candidate - getY()) <= 2.0) surface = candidate;
            }
        }
        if (Double.isNaN(surface)) return;
        double targetY = surface - 0.08;
        if (getY() < targetY) {
            setPos(getX(), targetY, getZ());
            Vec3 velocity = getDeltaMovement();
            if (velocity.y < 0) setDeltaMovement(velocity.x, 0, velocity.z);
        }
    }
}
