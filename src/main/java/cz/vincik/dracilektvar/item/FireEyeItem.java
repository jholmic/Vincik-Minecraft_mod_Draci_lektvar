package cz.vincik.dracilektvar.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;

public final class FireEyeItem extends Item {
    public FireEyeItem(Properties properties) { super(properties); }
    @Override public void onCraftedBy(ItemStack stack, Player player) {
        super.onCraftedBy(stack, player);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level().dimension() == Level.OVERWORLD) {
            FireEyeSearch.prefetch(serverPlayer.level(), serverPlayer);
        }
    }
    @Override public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof ServerPlayer player && level.dimension() == Level.OVERWORLD) FireEyeSearch.prefetch(level, player);
    }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;
        if (level.dimension() != Level.OVERWORLD) {
            player.sendSystemMessage(Component.translatable("message.draci_lektvar.fire_eye.overworld"));
        } else {
            FireEyeSearch.start(serverLevel, serverPlayer, hand);
        }
        return InteractionResult.CONSUME;
    }
}
