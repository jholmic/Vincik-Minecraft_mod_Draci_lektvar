package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.entity.ModEntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class CarItem extends Item {
    private final int color;
    public CarItem(Properties properties, int color) { super(properties); this.color = color; }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        var pos = context.getClickedPos().relative(context.getClickedFace());
        var car = ModEntities.CAR.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (car == null) return InteractionResult.FAIL;
        car.setCarColor(color); car.setPos(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5); car.setYRot(player.getYRot());
        if (!level.noCollision(car)) return InteractionResult.FAIL;
        if (!level.isClientSide()) { level.addFreshEntity(car); context.getItemInHand().consume(1, player); }
        return InteractionResult.SUCCESS;
    }
}
