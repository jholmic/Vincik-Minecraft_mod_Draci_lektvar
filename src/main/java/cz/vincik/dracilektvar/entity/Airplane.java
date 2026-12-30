package cz.vincik.dracilektvar.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.damagesource.DamageSource;
import org.jspecify.annotations.Nullable;

/** A small player-controlled airplane. Color is stored and synchronized with the entity. */
public class Airplane extends PathfinderMob {
    private double runwayDistance;
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Airplane.class, EntityDataSerializers.INT);
    public Airplane(EntityType<? extends Airplane> type, Level level) { super(type, level); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 0.0); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) { super.defineSynchedData(data); data.define(COLOR, 0); }
    public int getPlaneColor() { return Math.clamp(entityData.get(COLOR), 0, 15); }
    public void setPlaneColor(int color) { entityData.set(COLOR, Math.clamp(color, 0, 15)); }
    @Override protected void addAdditionalSaveData(ValueOutput out) { super.addAdditionalSaveData(out); out.putInt("PlaneColor", getPlaneColor()); }
    @Override protected void readAdditionalSaveData(ValueInput in) { super.readAdditionalSaveData(in); setPlaneColor(in.getIntOr("PlaneColor", 0)); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isFlyingVehicle() { return true; }
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(boolean onGround, BlockState state, BlockPos pos) { resetFallDistance(); }
    @Override public void tick() {
        super.tick();
        resetFallDistance();
        for (Entity passenger : getPassengers()) passenger.resetFallDistance();
    }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions size, float partialTick) { return new Vec3(0, 0.9, 0); }
    @Override public @Nullable LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isVehicle() && !player.isSecondaryUseActive()) {
            if (!level().isClientSide()) player.startRiding(this, false, true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    @Override protected Vec3 getRiddenInput(Player rider, Vec3 input) {
        float forward = rider.zza > 0 ? Mth.cos(rider.getXRot() * Mth.DEG_TO_RAD) : 0;
        float vertical = rider.zza > 0 ? -Mth.sin(rider.getXRot() * Mth.DEG_TO_RAD) : 0;
        if (rider.isJumping()) vertical += 0.65F;
        return new Vec3(0, vertical, forward);
    }
    @Override protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input); setNoGravity(true);
        float yaw = rider.getYRot(); setRot(yaw, 0); yRotO = yBodyRot = yHeadRot = yaw;
    }
    @Override public void travel(Vec3 input) {
        if (isVehicle() && getControllingPassenger() instanceof Player) {
            if (onGround()) {
                Player pilot = (Player) getControllingPassenger();
                if (pilot.zza <= 0) runwayDistance = 0;
                if (pilot.isJumping() && runwayDistance >= 2.0 && pilot.zza > 0) {
                    runwayDistance = 0;
                    Vec3 takeoff = new Vec3(0, 0.32, 0.4).yRot(-getYRot() * Mth.DEG_TO_RAD);
                    setDeltaMovement(takeoff); move(MoverType.SELF, takeoff);
                    return;
                }
                Vec3 before = position();
                Vec3 ground = new Vec3(0, -0.08, pilot.zza > 0 ? 0.10 : 0).yRot(-getYRot() * Mth.DEG_TO_RAD);
                setDeltaMovement(ground); move(MoverType.SELF, ground);
                double travelled = position().subtract(before).horizontalDistance();
                runwayDistance = travelled < 0.01 ? 0 : Math.min(2.0, runwayDistance + travelled);
                return;
            }
            runwayDistance = 0;
            Vec3 movement = input.lengthSqr() > 1 ? input.normalize() : input;
            movement = movement.yRot(-getYRot() * Mth.DEG_TO_RAD).scale(0.85);
            setDeltaMovement(movement); move(MoverType.SELF, movement);
        } else { runwayDistance = 0; setNoGravity(false); super.travel(input); }
    }
}
