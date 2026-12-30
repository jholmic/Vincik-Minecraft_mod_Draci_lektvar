package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.entity.ModEntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class HelicopterItem extends Item {
    public HelicopterItem(Properties properties) { super(properties); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        var pos = context.getClickedPos().relative(context.getClickedFace());
        var helicopter = ModEntities.HELICOPTER.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (helicopter == null) return InteractionResult.FAIL;
        helicopter.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        helicopter.setYRot(player.getYRot());
        if (!level.noCollision(helicopter)) return InteractionResult.FAIL;
        if (!level.isClientSide()) { level.addFreshEntity(helicopter); context.getItemInHand().consume(1, player); }
        return InteractionResult.SUCCESS;
    }
}
