package cz.vincik.dracilektvar.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import cz.vincik.dracilektvar.entity.SniperBullet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;

public class SniperRifleItem extends Item {
    public SniperRifleItem(Properties properties) { super(properties); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return 72000; }
    @Override public void onUseTick(Level level, LivingEntity user, ItemStack weapon, int remaining) {
        if (level.isClientSide() || !(user instanceof Player player) || !player.isAlive()) return;
        ItemStack ammo = ItemStack.EMPTY;
        Item ammoType = weapon.is(ModItems.GLOCK) || weapon.is(ModItems.SCOPED_GLOCK) ? ModItems.GLOCK_AMMO
            : weapon.is(ModItems.AK) || weapon.is(ModItems.SCOPED_AK) ? ModItems.AK_AMMO : ModItems.SNIPER_AMMO;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(ammoType)) { ammo = inventory.getItem(i); break; }
        }
        if (ammo.isEmpty()) { player.stopUsingItem(); return; }
        SniperBullet bullet = new SniperBullet(level, player, ammo.copyWithCount(1));
        bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 5.0F, 0.1F);
        level.addFreshEntity(bullet);
        ammo.shrink(1);
        player.playSound(SoundEvents.CROSSBOW_SHOOT, 0.5F, 1.5F);
    }
}
