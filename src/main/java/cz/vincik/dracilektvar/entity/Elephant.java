package cz.vincik.dracilektvar.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** A peaceful savanna animal which wanders and flees instead of attacking. */
public class Elephant extends Zebra {
    public Elephant(EntityType<? extends Elephant> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() {
        return Zebra.createAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.20);
    }
    @Override public int getMaxSpawnClusterSize() { return 3; }
}
