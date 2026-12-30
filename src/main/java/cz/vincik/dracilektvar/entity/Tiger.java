package cz.vincik.dracilektvar.entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
public class Tiger extends Lion {
    public Tiger(EntityType<? extends Tiger> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() { return Lion.createAttributes().add(Attributes.ATTACK_DAMAGE, 4.0); }
}