package cz.vincik.dracilektvar.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

public class Monkey extends Zebra {
    public Monkey(EntityType<? extends Monkey> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() { return Zebra.createAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.28); }
    @Override protected void registerGoals() { super.registerGoals(); goalSelector.addGoal(2, new RestOnLeaves()); goalSelector.addGoal(3, new SeekTree()); }
    public boolean standingOnLeaves() { return level().getBlockState(blockPosition().below()).is(BlockTags.LEAVES); }
    private class RestOnLeaves extends Goal {
        RestOnLeaves() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() { return standingOnLeaves(); }
        @Override public boolean canContinueToUse() { return standingOnLeaves(); }
        @Override public void start() { getNavigation().stop(); }
        @Override public void tick() { getNavigation().stop(); }
    }
    private boolean nearTree() {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            var state = level().getBlockState(blockPosition().relative(d));
            if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) return true;
        }
        return false;
    }
    @Override public boolean onClimbable() { return nearTree() || super.onClimbable(); }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide() && horizontalCollision && nearTree()) {
            setDeltaMovement(getDeltaMovement().x, 0.22, getDeltaMovement().z); resetFallDistance();
        }
    }
    private class SeekTree extends Goal {
        private BlockPos target; private int ticks;
        SeekTree() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (getRandom().nextInt(100) != 0) return false;
            BlockPos center=blockPosition();
            for(int i=0;i<24;i++) {
                BlockPos p=center.offset(getRandom().nextInt(17)-8,getRandom().nextInt(7)-3,getRandom().nextInt(17)-8);
                if(level().getBlockState(p).is(BlockTags.LOGS)) { target=p; return true; }
            }
            return false;
        }
        @Override public void start() { ticks=100; getNavigation().moveTo(target.getX()+0.5,target.getY(),target.getZ()+0.5,1.0); }
        @Override public boolean canContinueToUse() { return ticks-- > 0 && target != null && level().getBlockState(target).is(BlockTags.LOGS); }
        @Override public void tick() { if (horizontalCollision && nearTree()) setDeltaMovement(getDeltaMovement().x,0.22,getDeltaMovement().z); }
    }
}
