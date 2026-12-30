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
	public static final EntityType<RocketProjectile> ROCKET_PROJECTILE = register("rocket_projectile", EntityType.Builder.<RocketProjectile>of(RocketProjectile::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(10).updateInterval(1));
	public static final Block STRONG_TNT = registerStrongTnt();
	private static Block registerStrongTnt() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DraciLektvar.id("strong_tnt"));
		return Registry.register(BuiltInRegistries.BLOCK, key, new StrongTntBlock(BlockBehaviour.Properties.of().setId(key).instabreak()));
	}
	public static final EntityType<Helicopter> HELICOPTER = register("helicopter", EntityType.Builder.of(Helicopter::new, MobCategory.MISC).sized(2.0F, 2.0F).clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Car> CAR = register("car", EntityType.Builder.of(Car::new, MobCategory.MISC).sized(2.4F, 3.6F).clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Airplane> AIRPLANE = register("airplane", EntityType.Builder.of(Airplane::new, MobCategory.MISC).sized(3.0F, 1.4F).clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Puma> PUMA = register("puma", EntityType.Builder.of(Puma::new, MobCategory.CREATURE).sized(1.0F, 1.5F).clientTrackingRange(8));
	public static final EntityType<Sailboat> SAILBOAT = register("sailboat", EntityType.Builder.<Sailboat>of(Sailboat::new, MobCategory.MISC).sized(3.0F, 1.0F).clientTrackingRange(12).updateInterval(3));
	public static final EntityType<Monkey> MONKEY = register("monkey", EntityType.Builder.of(Monkey::new, MobCategory.CREATURE).sized(0.65F, 1.0F).clientTrackingRange(8));
	public static final EntityType<Elephant> ELEPHANT = register("elephant",
		EntityType.Builder.of(Elephant::new, MobCategory.CREATURE).sized(2.0F, 4.0F).clientTrackingRange(10));
	public static final EntityType<Giraffe> GIRAFFE = register("giraffe",
		EntityType.Builder.of(Giraffe::new, MobCategory.CREATURE).sized(1.35F, 4.8F).clientTrackingRange(10));
	public static final EntityType<Zebra> ZEBRA = register("zebra",
		EntityType.Builder.of(Zebra::new, MobCategory.CREATURE).sized(1.0F, 1.85F).clientTrackingRange(10));
	public static final EntityType<SniperBullet> SNIPER_BULLET = register("sniper_bullet",
		EntityType.Builder.<SniperBullet>of(SniperBullet::new, MobCategory.MISC)
			.noLootTable().sized(0.15F, 0.15F).clientTrackingRange(10).updateInterval(1));
	public static final Block WHITE_ARMOR_LIGHT = registerWhiteLight();
	public static final Block GREEN_FIRE = registerGreenFire();
    private static Block registerWhiteLight() {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DraciLektvar.id("white_armor_light"));
        return Registry.register(BuiltInRegistries.BLOCK, key, new WhiteArmorLightBlock(
            BlockBehaviour.Properties.of().setId(key).noCollision().noOcclusion().replaceable().strength(-1.0F)
                .lightLevel(net.minecraft.world.level.block.LightBlock.LIGHT_EMISSION)));
    }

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

	public static final EntityType<Tiger> TIGER = register("tiger",
		EntityType.Builder.of(Tiger::new, MobCategory.CREATURE).sized(1.4F, 2.0F).clientTrackingRange(8));

	public static final EntityType<Lion> LION = register("lion",
		EntityType.Builder.of(Lion::new, MobCategory.CREATURE).sized(1.4F, 2.0F).clientTrackingRange(8));

	public static final EntityType<Seal> SEAL = register("seal",
		EntityType.Builder.of(Seal::new, MobCategory.WATER_CREATURE).sized(0.85F, 0.98F).clientTrackingRange(8));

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
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof net.minecraft.world.entity.item.PrimedTnt tnt && level.getBlockState(net.minecraft.core.BlockPos.containing(tnt.getX(), tnt.getY(), tnt.getZ())).is(STRONG_TNT)) tnt.setBlockState(STRONG_TNT.defaultBlockState());
		});
		FabricDefaultAttributeRegistry.register(HELICOPTER, Helicopter.createAttributes());
		FabricDefaultAttributeRegistry.register(CAR, Car.createAttributes());
		FabricDefaultAttributeRegistry.register(AIRPLANE, Airplane.createAttributes());
		FabricDefaultAttributeRegistry.register(PUMA, Puma.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA), MobCategory.CREATURE, PUMA, 20, 1, 2);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(PUMA, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) && level.getRawBrightness(pos, 0) > 8);
		FabricDefaultAttributeRegistry.register(MONKEY, Monkey.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_JUNGLE), MobCategory.CREATURE, MONKEY, 18, 2, 4);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA), MobCategory.CREATURE, MONKEY, 22, 2, 4);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(MONKEY, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(net.minecraft.tags.BlockTags.LEAVES));
		FabricDefaultAttributeRegistry.register(ELEPHANT, Elephant.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA),
			MobCategory.CREATURE, ELEPHANT, 14, 1, 3);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(ELEPHANT, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
				&& level.getRawBrightness(pos, 0) > 8);
		FabricDefaultAttributeRegistry.register(GIRAFFE, Giraffe.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA),
			MobCategory.CREATURE, GIRAFFE, 16, 1, 3);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(GIRAFFE, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
				&& level.getRawBrightness(pos, 0) > 8);
		FabricDefaultAttributeRegistry.register(ZEBRA, Zebra.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA),
			MobCategory.CREATURE, ZEBRA, 20, 2, 4);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(ZEBRA, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
				&& level.getRawBrightness(pos, 0) > 8);
		FabricDefaultAttributeRegistry.register(FIRE_DRAGON, FireDragon.createAttributes());
		FabricDefaultAttributeRegistry.register(SEAL, Seal.createAttributes());
		FabricDefaultAttributeRegistry.register(LION, Lion.createAttributes());
		FabricDefaultAttributeRegistry.register(TIGER, Tiger.createAttributes());
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA),
			MobCategory.CREATURE, TIGER, 16, 1, 2);
		SavannaLionSpawner.register();
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_SAVANNA),
			MobCategory.CREATURE, LION, 24, 1, 3);
		net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
			net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN),
			MobCategory.WATER_CREATURE, SEAL, 8, 5, 5);
		cz.vincik.dracilektvar.mixin.SpawnPlacementsAccessor.draciLektvar$register(SEAL, net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER));
	}

	private ModEntities() {
	}
}
