package cz.vincik.dracilektvar.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.DragonFlightHistory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Fire Dragon.
 *  - Wild (full grown): attacks players, bites hard and spits green fire.
 *  - Hatched from a Fire Dragon Egg: starts at 1/10 size, belongs to the player and is friendly.
 *    Feed it any meat to make it grow. From half size it can wear a saddle and be ridden (it flies where you look).
 */
public class FireDragon extends TamableAnimal {
	// ---- numbers that are easy to change ----
	public static final double MAX_HEALTH = 200.0;     // same as the Ender Dragon
	public static final double BITE_DAMAGE = 12.0;     // Ender Dragon bite is 10 -> slightly stronger
	public static final float BABY_SCALE = 0.1F;       // a baby is 1/10 of a grown dragon
	public static final float GROWTH_PER_MEAT = 0.025F; // 40 pieces of meat = fully grown
	public static final float RIDE_GROWTH = 0.5F;      // can be saddled and ridden from half size
	public static final float FIRE_GROWTH = 0.5F;      // spits fire from half size
	public static final double RIDING_SPEED_BLOCKS_PER_SECOND = 75.0;

	private static final EntityDataAccessor<Float> DATA_GROWTH = SynchedEntityData.defineId(FireDragon.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Boolean> DATA_SADDLED = SynchedEntityData.defineId(FireDragon.class, EntityDataSerializers.BOOLEAN);

	// used only for drawing the Ender-Dragon-style model (wings, neck and tail follow these)
	public final DragonFlightHistory flightHistory = new DragonFlightHistory();
	public float flapTime;
	public float oFlapTime;
	private int riderFireCooldown;

	public FireDragon(final EntityType<? extends FireDragon> type, final Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 20, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, MAX_HEALTH)
			.add(Attributes.ATTACK_DAMAGE, BITE_DAMAGE)
			.add(Attributes.FLYING_SPEED, RIDING_SPEED_BLOCKS_PER_SECOND / 20.0)
			.add(Attributes.MOVEMENT_SPEED, 0.3)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
			.add(Attributes.CAMERA_DISTANCE, 12.0);
	}

	@Override
	protected PathNavigation createNavigation(final Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(2, new DragonAttackGoal(this));
		this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0, 12.0F, 4.0F) {
			@Override
			public boolean canUse() {
				return !FireDragon.this.isVehicle() && super.canUse();
			}
			@Override
			public boolean canContinueToUse() {
				return !FireDragon.this.isVehicle() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(5, new DragonWanderGoal(this));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));

		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
		// wild dragons hunt players; tame ones never do
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true,
			(target, level) -> !this.isTame()));
	}

	// ================= growth and saddle =================

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_GROWTH, 1.0F);   // wild dragons are full grown
		entityData.define(DATA_SADDLED, false);
	}

	/** 0 = just hatched, 1 = full grown. */
	public float getGrowth() {
		return this.entityData.get(DATA_GROWTH);
	}

	public void setGrowth(final float growth) {
		float g = Math.clamp(growth, 0.0F, 1.0F);
		this.entityData.set(DATA_GROWTH, g);
		// size and bite strength follow the growth
		this.getAttribute(Attributes.SCALE).setBaseValue(BABY_SCALE + (1.0F - BABY_SCALE) * g);
		this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0 + (BITE_DAMAGE - 2.0) * g);
	}

	public boolean isSaddled() {
		return this.entityData.get(DATA_SADDLED);
	}

	public void setSaddled(final boolean saddled) {
		this.entityData.set(DATA_SADDLED, saddled);
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putFloat("Growth", this.getGrowth());
		output.putBoolean("Saddled", this.isSaddled());
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setGrowth(input.getFloatOr("Growth", 1.0F));
		this.setSaddled(input.getBooleanOr("Saddled", false));
	}

	// ================= right-click: feed, saddle, ride, sit =================

	@Override
	public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		this.restoreLocalOwner(player);
		if (!this.isTame() || !this.isOwnedBy(player)) {
			return InteractionResult.PASS;   // wild dragons can't be tamed by hand
		}

		// any meat: grow and heal
		if (stack.is(ItemTags.MEAT)) {
			if (this.getGrowth() >= 1.0F && this.getHealth() >= this.getMaxHealth()) {
				return InteractionResult.PASS;   // full and healthy: not hungry
			}
			this.usePlayerItem(player, hand, stack);
			this.heal(10.0F);
			this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
			if (!this.level().isClientSide()) {
				this.setGrowth(this.getGrowth() + GROWTH_PER_MEAT);
				this.level().broadcastEntityEvent(this, (byte) 7);   // hearts
				player.sendOverlayMessage(Component.translatable("message.draci_lektvar.fire_dragon.growth",
					Math.round(this.getGrowth() * 100)));
			}
			return InteractionResult.SUCCESS;
		}

		// saddle
		if (stack.is(Items.SADDLE) && !this.isSaddled()) {
			if (this.getGrowth() < RIDE_GROWTH) {
				if (!this.level().isClientSide()) {
					player.sendOverlayMessage(Component.translatable("message.draci_lektvar.fire_dragon.too_small",
						Math.round(RIDE_GROWTH * 100)));
				}
				return InteractionResult.SUCCESS;
			}
			this.usePlayerItem(player, hand, stack);
			this.setSaddled(true);
			this.playSound(SoundEvents.HORSE_SADDLE.value(), 1.0F, 1.0F);
			return InteractionResult.SUCCESS;
		}

		// empty hand: sneak = sit/stand, otherwise ride (if saddled)
		if (stack.isEmpty()) {
			if (!this.level().isClientSide()) {
				if (!player.isSecondaryUseActive() && this.isSaddled() && this.getGrowth() >= RIDE_GROWTH && !this.isVehicle()) {
					this.setOrderedToSit(false);
					this.setInSittingPose(false);
					player.startRiding(this, false, true);
				} else {
					this.setOrderedToSit(!this.isOrderedToSit());
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	// Older development launches used a different random player name each time.
	// Only the owner of the local single-player world can recover an offline-owned dragon.
	private void restoreLocalOwner(Player player) {
		if (this.isTame() && !this.isOwnedBy(player) && this.getOwner() == null
			&& player instanceof ServerPlayer serverPlayer
			&& serverPlayer.level().getServer().isSingleplayer()
			&& serverPlayer.level().getServer().isSingleplayerOwner(serverPlayer.nameAndId())) {
			this.setOwner(player);
		}
	}

	// ================= riding (flies where the rider looks, like the Happy Ghast) =================

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return this.isSaddled() && this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
	}

	@Override
	public boolean isFlyingVehicle() {
		return true;
	}

	@Override
	protected Vec3 getRiddenInput(final Player rider, final Vec3 selfInput) {
		float strafe = rider.xxa * 0.5F;
		float forward = 0.0F;
		float up = 0.0F;
		if (rider.zza != 0.0F) {
			forward = Mth.cos(rider.getXRot() * Mth.DEG_TO_RAD);
			up = -Mth.sin(rider.getXRot() * Mth.DEG_TO_RAD);
			if (rider.zza < 0.0F) {   // backwards is slower
				forward *= -0.5F;
				up *= -0.5F;
			}
		}
		if (rider.isJumping()) {
			up += 0.5F;                // space = go up
		}
		return new Vec3(strafe, up, forward);
	}

	@Override
	protected void tickRidden(final Player rider, final Vec3 riddenInput) {
		super.tickRidden(rider, riddenInput);
		this.setNoGravity(true);
		float yRot = this.getYRot() + Mth.wrapDegrees(rider.getYRot() - this.getYRot()) * 0.15F;
		this.setRot(yRot, rider.getXRot() * 0.5F);
		this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
	}

	@Override
	public void travel(final Vec3 input) {
		if (this.isVehicle() && this.getControllingPassenger() instanceof Player) {
			// Input is relative to the rider; one full-speed tick covers 75 / 20 blocks.
			Vec3 movement = input.lengthSqr() > 1.0 ? input.normalize() : input;
			movement = movement.yRot(-this.getYRot() * Mth.DEG_TO_RAD)
				.scale(RIDING_SPEED_BLOCKS_PER_SECOND / 20.0);
			this.setDeltaMovement(movement);
			this.move(MoverType.SELF, movement);
		} else {
			super.travel(input);
		}
	}

	// ================= every tick =================

	@Override
	public void aiStep() {
		if (this.getFirstPassenger() instanceof Player rider) {
			this.restoreLocalOwner(rider);
		}
		super.aiStep();
		if (this.riderFireCooldown > 0) {
			this.riderFireCooldown--;
		}
		// sitting dragons land; flying ones hover
		if (this.isOrderedToSit() && !this.isVehicle()) {
			this.setNoGravity(false);
		} else {
			this.setNoGravity(true);
		}
		// wing flapping like the Ender Dragon (faster when slow, slower when gliding)
		this.oFlapTime = this.flapTime;
		Vec3 movement = this.getDeltaMovement();
		float flapSpeed = 0.2F / ((float) movement.horizontalDistance() * 10.0F + 1.0F);
		flapSpeed *= (float) Math.pow(2.0, movement.y);
		this.flapTime += (this.onGround() ? 0.05F : flapSpeed) * (this.getGrowth() < 0.5F ? 1.5F : 1.0F);
		// the Ender Dragon model faces the opposite way to normal mobs -> +180
		this.flightHistory.record(this.getY(), Mth.wrapDegrees(this.yBodyRot + 180.0F));
	}

	@Override
	public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
		return false;
	}

	@Override
	protected void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
		super.dropCustomDeathLoot(level, source, killedByPlayer);
		if (killedByPlayer && !this.isTame()) this.spawnAtLocation(level, ModItems.FIRE_DRAGON_EGG);
		if (this.isSaddled()) {
			this.spawnAtLocation(level, Items.SADDLE);
		}
	}

	/** Spit a green fireball at a target. */
	void shootFireballAt(final LivingEntity target) {
		Vec3 mouth = this.position().add(0.0, this.getBbHeight() * 0.6, 0.0);
		Vec3 direction = target.position().subtract(mouth);
		this.shootFireball(mouth, direction);
	}

	public void shootForRider(final Player rider) {
		if (this.level().isClientSide() || this.getControllingPassenger() != rider
			|| this.getGrowth() < FIRE_GROWTH || this.riderFireCooldown > 0) {
			return;
		}
		Vec3 direction = rider.getLookAngle();
		Vec3 muzzle = this.getRiderViewPoint(1.0F).add(direction.scale(0.6));
		GreenFireball fireball = new GreenFireball(this.level(), this, direction);
		fireball.setPos(muzzle);
		this.level().addFreshEntity(fireball);
		this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 4.0F * this.getScale(), 1.0F);
		this.riderFireCooldown = 20;
	}

	/** Shared position for the rider's first-person view and fireball muzzle. */
	public Vec3 getRiderViewPoint(float partialTick) {
		float yaw = this.getYRot(partialTick) * Mth.DEG_TO_RAD;
		double forward = this.getBbWidth() * 1.1;
		return this.getPosition(partialTick).add(-Mth.sin(yaw) * forward, this.getBbHeight() * 0.8, Mth.cos(yaw) * forward);
	}

	private void shootFireball(final Vec3 mouth, final Vec3 direction) {
		GreenFireball fireball = new GreenFireball(this.level(), this, direction);
		fireball.setPos(mouth.add(direction.normalize().scale(this.getBbWidth() * 0.6)));
		this.level().addFreshEntity(fireball);
		this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 4.0F * this.getScale(), 1.0F);
	}

	// ================= sounds =================

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.ENDER_DRAGON_GROWL;
	}

	@Override
	protected SoundEvent getHurtSound(final DamageSource source) {
		return SoundEvents.ENDER_DRAGON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENDER_DRAGON_HURT;
	}

	@Override
	protected float getSoundVolume() {
		return 0.5F + 2.5F * this.getGrowth();
	}

	@Override
	public float getVoicePitch() {
		return 1.0F + (1.0F - this.getGrowth()) * 0.8F;   // babies squeak
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	// ================= no breeding (new dragons only come from eggs) =================

	@Override
	public boolean isFood(final ItemStack itemStack) {
		return false;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return null;
	}

	// ================= AI =================

	/** Fly at the target, bite when close, spit green fire when further away. */
	static class DragonAttackGoal extends Goal {
		private final FireDragon dragon;
		private int biteCooldown;
		private int fireCooldown = 40;

		DragonAttackGoal(final FireDragon dragon) {
			this.dragon = dragon;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = this.dragon.getTarget();
			return target != null && target.isAlive() && !this.dragon.isOrderedToSit() && !this.dragon.isVehicle();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			LivingEntity target = this.dragon.getTarget();
			if (target == null) {
				return;
			}
			this.dragon.getLookControl().setLookAt(target, 30.0F, 30.0F);
			double reach = this.dragon.getBbWidth() * 0.6 + 1.5;
			double dist = this.dragon.distanceTo(target);

			// fly towards the target, staying a bit above it
			this.dragon.getMoveControl().setWantedPosition(target.getX(), target.getY() + this.dragon.getBbHeight() * 0.3, target.getZ(), 1.2);

			if (this.biteCooldown > 0) {
				this.biteCooldown--;
			}
			if (this.fireCooldown > 0) {
				this.fireCooldown--;
			}
			if (dist <= reach && this.biteCooldown <= 0 && this.dragon.level() instanceof ServerLevel level) {
				this.dragon.doHurtTarget(level, target);
				this.biteCooldown = 20;
			} else if (dist > reach + 3.0 && this.fireCooldown <= 0 && this.dragon.getGrowth() >= FIRE_GROWTH
				&& this.dragon.hasLineOfSight(target)) {
				this.dragon.shootFireballAt(target);
				this.fireCooldown = 80 + this.dragon.getRandom().nextInt(60);
			}
		}
	}

	/** Fly around to random spots above the ground. */
	static class DragonWanderGoal extends Goal {
		private final FireDragon dragon;
		private int timeLeft;
		private Vec3 goal = Vec3.ZERO;

		DragonWanderGoal(final FireDragon dragon) {
			this.dragon = dragon;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return !this.dragon.isOrderedToSit() && !this.dragon.isVehicle() && this.dragon.getRandom().nextInt(30) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.timeLeft > 0 && !this.dragon.isOrderedToSit() && !this.dragon.isVehicle() && this.dragon.getTarget() == null;
		}

		@Override
		public void start() {
			float size = this.dragon.getScale();
			double range = 6.0 + 26.0 * size;
			double x = this.dragon.getX() + (this.dragon.getRandom().nextDouble() * 2.0 - 1.0) * range;
			double z = this.dragon.getZ() + (this.dragon.getRandom().nextDouble() * 2.0 - 1.0) * range;
			int ground = this.dragon.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
			double y = ground + 2.0 + this.dragon.getRandom().nextDouble() * (3.0 + 15.0 * size);
			if (this.dragon.isTame() && this.dragon.getOwner() != null) {
				// pets stay near their owner
				LivingEntity owner = this.dragon.getOwner();
				x = Math.clamp(x, owner.getX() - 12, owner.getX() + 12);
				z = Math.clamp(z, owner.getZ() - 12, owner.getZ() + 12);
			}
			this.goal = new Vec3(x, y, z);
			this.timeLeft = 200;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			this.timeLeft--;
			if (this.dragon.position().distanceToSqr(this.goal) < 4.0) {
				this.timeLeft = 0;   // arrived
			} else {
				// the flying move control needs the destination every tick
				this.dragon.getMoveControl().setWantedPosition(this.goal.x, this.goal.y, this.goal.z, 0.8);
			}
		}
	}
}
