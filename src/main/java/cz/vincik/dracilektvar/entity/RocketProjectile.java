package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class RocketProjectile extends ThrowableItemProjectile {
    public RocketProjectile(EntityType<? extends RocketProjectile> type, Level level) { super(type, level); setNoGravity(true); }
    public RocketProjectile(Level level, LivingEntity owner, ItemStack ammo) { super(ModEntities.ROCKET_PROJECTILE, owner, level, ammo); setNoGravity(true); }
    @Override protected Item getDefaultItem() { return ModItems.ROCKET_AMMO; }
    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            level().explode(this, getX(), getY(), getZ(), 4.0F, Level.ExplosionInteraction.TNT);
            discard();
        }
    }
    @Override public void tick() { super.tick(); if (!level().isClientSide() && tickCount > 100) discard(); }
}
