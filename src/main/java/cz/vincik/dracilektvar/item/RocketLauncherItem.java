package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.entity.RocketProjectile;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RocketLauncherItem extends Item {
    public RocketLauncherItem(Properties properties) { super(properties); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack ammo = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.ROCKET_AMMO)) { ammo = player.getInventory().getItem(i); break; }
        }
        if (ammo.isEmpty()) return InteractionResult.FAIL;
        if (!level.isClientSide()) {
            RocketProjectile rocket = new RocketProjectile(level, player, ammo.copyWithCount(1));
            rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 2.0F, 0.0F);
            level.addFreshEntity(rocket);
            ammo.consume(1, player);
            player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.0F, 0.8F);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 10);
        }
        return InteractionResult.SUCCESS;
    }
}
