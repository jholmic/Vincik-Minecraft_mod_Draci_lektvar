package cz.vincik.dracilektvar.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Fireball spat by the Fire Dragon. Where it hits, it leaves a green fire cloud on the ground. */
public class GreenFireball extends AbstractHurtingProjectile implements ItemSupplier {
	public GreenFireball(final EntityType<? extends GreenFireball> type, final Level level) {
		super(type, level);
	}

	public GreenFireball(final Level level, final LivingEntity dragon, final Vec3 direction) {
		super(ModEntities.GREEN_FIREBALL, dragon, direction, level);
	}

	@Override
	protected void onHit(final HitResult hitResult) {
		super.onHit(hitResult);
		if (!this.level().isClientSide()) {
			GreenFireCloud cloud = new GreenFireCloud(this.level(), this.getX(), this.getY(), this.getZ());
			if (this.getOwner() instanceof LivingEntity owner) {
				cloud.setOwner(owner);
			}
			this.level().addFreshEntity(cloud);
			this.discard();
		}
	}

	@Override
	protected ParticleOptions getTrailParticle() {
		return new DustParticleOptions(GreenFireCloud.GREEN, 1.5F);
	}

	@Override
	protected boolean shouldBurn() {
		return false;
	}

	/** Drawn on screen like a fire charge. */
	@Override
	public ItemStack getItem() {
		return new ItemStack(Items.FIRE_CHARGE);
	}
}
