package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.DraciLektvar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/**
 * Green dragon fire lying on the ground (the Ender Dragon's is violet).
 * Anyone standing in it loses 3.5 health every half second.
 * It does not hurt the dragon that made it, nor that dragon's owner.
 */
public class GreenFireCloud extends AreaEffectCloud {
	public static final int GREEN = 0x33FF33;
	public static final float DAMAGE_PER_HALF_SECOND = 3.5F;
	private static final int DAMAGE_EVERY_TICKS = 10;   // 20 ticks = 1 second

	public GreenFireCloud(final Level level, final double x, final double y, final double z) {
		super(level, x, y, z);
		this.setCustomParticle(DraciLektvar.GREEN_FLAME);
		this.setRadius(3.0F);
		this.setDuration(300);                                        // 15 seconds
		this.setRadiusPerTick((6.0F - this.getRadius()) / this.getDuration());   // slowly grows to 6 blocks
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel level && !this.isWaiting() && this.tickCount % DAMAGE_EVERY_TICKS == 0) {
			placeFlames(level);
			LivingEntity owner = this.getOwner();
			float radius = this.getRadius();
			for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.0, 1.0, 0.0))) {
				if (victim == owner || !victim.isAlive()) {
					continue;
				}
				if (owner instanceof FireDragon dragon && dragon.isTame() && dragon.isOwnedBy(victim)) {
					continue;   // a tame dragon's fire does not burn its owner
				}
				double dx = victim.getX() - this.getX();
				double dz = victim.getZ() - this.getZ();
				if (dx * dx + dz * dz <= radius * radius) {
					victim.hurtServer(level, this.damageSources().indirectMagic(this, owner),
						DAMAGE_PER_HALF_SECOND);
				}
			}
		}
	}

	private void placeFlames(ServerLevel level) {
		int range = Mth.ceil(this.getRadius());
		BlockPos center = this.blockPosition();
		for (int x = -range; x <= range; x++) {
			for (int z = -range; z <= range; z++) {
				if (x * x + z * z > this.getRadius() * this.getRadius()) continue;
				for (int y = 2; y >= -2; y--) {
					BlockPos pos = center.offset(x, y, z);
					if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
						level.setBlock(pos, ModEntities.GREEN_FIRE.defaultBlockState(), 3);
						level.scheduleTick(pos, ModEntities.GREEN_FIRE, GreenFireBlock.BURN_DELAY_TICKS);
						break;
					}
				}
			}
		}
	}
}
