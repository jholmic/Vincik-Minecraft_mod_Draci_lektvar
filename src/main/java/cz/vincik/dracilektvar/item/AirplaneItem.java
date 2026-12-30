package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.entity.ModEntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class AirplaneItem extends Item {
    private final int color;
    public AirplaneItem(Properties properties, int color) { super(properties); this.color = color; }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        var pos = context.getClickedPos().relative(context.getClickedFace());
        var plane = ModEntities.AIRPLANE.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (plane == null) return InteractionResult.FAIL;
        plane.setPlaneColor(color); plane.setPos(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5); plane.setYRot(player.getYRot());
        if (!level.noCollision(plane)) return InteractionResult.FAIL;
        if (!level.isClientSide()) { level.addFreshEntity(plane); context.getItemInHand().consume(1, player); }
        return InteractionResult.SUCCESS;
    }
}
