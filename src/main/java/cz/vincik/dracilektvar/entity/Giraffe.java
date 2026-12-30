package cz.vincik.dracilektvar.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A tall peaceful savanna animal, sharing the zebra's wandering and fleeing goals. */
public class Giraffe extends Zebra {
    public Giraffe(EntityType<? extends Giraffe> type, Level level) { super(type, level); }
    @Override public int getMaxSpawnClusterSize() { return 3; }
}
