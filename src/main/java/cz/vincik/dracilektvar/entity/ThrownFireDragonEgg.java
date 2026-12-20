package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * A thrown Fire Dragon Egg. Where it lands, a baby Fire Dragon hatches (always).
 * The baby belongs to the player who threw the egg, so it is friendly.
 */
public class ThrownFireDragonEgg extends ThrowableItemProjectile {
	public ThrownFireDragonEgg(final EntityType<? extends ThrownFireDragonEgg> type, final Level level) {
		super(type, level);
	}

	public ThrownFireDragonEgg(final Level level, final LivingEntity thrower, final ItemStack itemStack) {
		super(ModEntities.FIRE_DRAGON_EGG, thrower, level, itemStack);
	}

	public ThrownFireDragonEgg(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
		super(ModEntities.FIRE_DRAGON_EGG, x, y, z, level, itemStack);
	}

	@Override
	protected void onHit(final HitResult hitResult) {
		super.onHit(hitResult);
		if (!this.level().isClientSide()) {
			FireDragon baby = ModEntities.FIRE_DRAGON.create(this.level(), EntitySpawnReason.TRIGGERED);
			if (baby != null) {
				baby.setGrowth(0.0F);
				baby.snapTo(this.getX(), this.getY() + 0.2, this.getZ(), this.getYRot(), 0.0F);
				if (this.getOwner() instanceof Player player) {
					baby.tame(player);
				}
				this.level().addFreshEntity(baby);
			}
			this.level().broadcastEntityEvent(this, (byte) 3);
			this.discard();
		}
	}

	@Override
	public void handleEntityEvent(final byte id) {
		if (id == 3) {
			for (int i = 0; i < 12; i++) {
				this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(),
					(this.random.nextFloat() - 0.5) * 0.1, this.random.nextFloat() * 0.1, (this.random.nextFloat() - 0.5) * 0.1);
			}
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.FIRE_DRAGON_EGG;
	}
}
