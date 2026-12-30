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

/** A small player-controlled aircar. Color is stored and synchronized with the entity. */
public class Car extends PathfinderMob {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Car.class, EntityDataSerializers.INT);
    public Car(EntityType<? extends Car> type, Level level) { super(type, level); setPersistenceRequired(); }
    public static AttributeSupplier.Builder createAttributes() { return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) { super.defineSynchedData(data); data.define(COLOR, 0); }
    public int getCarColor() { return Math.clamp(entityData.get(COLOR), 0, 15); }
    public void setCarColor(int color) { entityData.set(COLOR, Math.clamp(color, 0, 15)); }
    @Override protected void addAdditionalSaveData(ValueOutput out) { super.addAdditionalSaveData(out); out.putInt("CarColor", getCarColor()); }
    @Override protected void readAdditionalSaveData(ValueInput in) { super.readAdditionalSaveData(in); setCarColor(in.getIntOr("CarColor", 0)); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(boolean onGround, BlockState state, BlockPos pos) { resetFallDistance(); }
    @Override public void tick() {
        super.tick();
        resetFallDistance();
        for (Entity passenger : getPassengers()) passenger.resetFallDistance();
    }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions size, float partialTick) { return new Vec3(0, 1.25, 0); }
    @Override public @Nullable LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isVehicle() && !player.isSecondaryUseActive()) {
            if (!level().isClientSide()) player.startRiding(this, false, true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    @Override protected Vec3 getRiddenInput(Player rider, Vec3 input) { return new Vec3(0, 0, rider.zza); }
    @Override protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input); float yaw = rider.getYRot(); setRot(yaw, 0); yRotO = yBodyRot = yHeadRot = yaw;
    }
    @Override public void travel(Vec3 input) {
        if (isVehicle() && getControllingPassenger() instanceof Player) { setSpeed(0.65F); super.travel(new Vec3(0, 0, input.z)); }
        else super.travel(input);
    }
}
