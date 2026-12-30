package cz.vincik.dracilektvar.entity;
import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Small non-recoverable projectile with fixed damage independent of speed. */
public class SniperBullet extends ThrowableItemProjectile {
    public SniperBullet(EntityType<? extends SniperBullet> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }
    public SniperBullet(Level level, LivingEntity owner, ItemStack ammunition) {
        super(ModEntities.SNIPER_BULLET, owner, level, ammunition);
        setNoGravity(true);
    }
    @Override protected Item getDefaultItem() { return ModItems.SNIPER_AMMO; }
    @Override protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level() instanceof ServerLevel serverLevel) {
            float damage = getItem().is(ModItems.GLOCK_AMMO) ? 2.0F : getItem().is(ModItems.AK_AMMO) ? 6.0F : 4.0F;
            hit.getEntity().hurtServer(serverLevel, damageSources().thrown(this, getOwner()), damage);
        }
    }
    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) discard();
    }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount > 100) discard();
    }
}
