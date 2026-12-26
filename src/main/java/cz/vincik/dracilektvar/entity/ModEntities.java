package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.DraciLektvar;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** All entities (mobs and flying things) added by the mod. */
public final class ModEntities {
	public static final Block GREEN_FIRE = registerGreenFire();

	private static Block registerGreenFire() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DraciLektvar.id("green_fire"));
		return Registry.register(BuiltInRegistries.BLOCK, key, new GreenFireBlock(
			BlockBehaviour.Properties.of().setId(key).noCollision().noOcclusion().replaceable().lightLevel(state -> 15)));
	}
	/** The Fire Dragon. Adults are as big as the Ender Dragon; babies are 1/10 of that (via the SCALE attribute). */
	public static final EntityType<FireDragon> FIRE_DRAGON = register("fire_dragon",
		EntityType.Builder.of(FireDragon::new, MobCategory.CREATURE)
			.fireImmune()
			.sized(5.0F, 3.0F)               // hit box of a full-grown dragon (blocks)
			.passengerAttachments(3.0F)     // where the rider sits
			.clientTrackingRange(10));

	/** Fireball the dragon spits; it leaves a green fire cloud where it lands. */
	public static final EntityType<GreenFireball> GREEN_FIREBALL = register("green_fireball",
		EntityType.Builder.<GreenFireball>of(GreenFireball::new, MobCategory.MISC)
			.noLootTable().sized(1.0F, 1.0F).clientTrackingRange(4).updateInterval(10));

	/** A thrown Fire Dragon Egg (like a thrown chicken egg). */
	public static final EntityType<ThrownFireDragonEgg> FIRE_DRAGON_EGG = register("fire_dragon_egg",
		EntityType.Builder.<ThrownFireDragonEgg>of(ThrownFireDragonEgg::new, MobCategory.MISC)
			.noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DraciLektvar.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(FIRE_DRAGON, FireDragon.createAttributes());
	}

	private ModEntities() {
	}
}
