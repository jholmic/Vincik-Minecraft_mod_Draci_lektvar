package cz.vincik.dracilektvar;

import cz.vincik.dracilektvar.entity.ModEntities;
import cz.vincik.dracilektvar.item.ModItems;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.SimpleParticleType;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import cz.vincik.dracilektvar.entity.FireDragon;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DraciLektvar implements ModInitializer {
	private static final WeakHashMap<ServerPlayer, Integer> DRAGON_SHOTS = new WeakHashMap<>();
	private static final WeakHashMap<ServerPlayer, Integer> SONIC_SHOTS = new WeakHashMap<>(); private static final WeakHashMap<ServerPlayer, Integer> WITHER_SHOTS = new WeakHashMap<>();
	public static final String MOD_ID = "draci_lektvar";
	public static final SimpleParticleType GREEN_FLAME = Registry.register(
		BuiltInRegistries.PARTICLE_TYPE, id("green_flame"), FabricParticleTypes.simple());

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		ModEntities.init();
		cz.vincik.dracilektvar.item.FireEyeSearch.register();
		ChickenTransformation.EFFECT.value();
		SpiderTransformation.EFFECT.value();
		SmallTransformation.EFFECT.value();
		LargeTransformation.EFFECT.value();
		DragonTransformation.EFFECT.value();
		ParrotTransformation.EFFECT.value();
		PandaTransformation.EFFECT.value();
		DolphinTransformation.EFFECT.value();
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) -> {
			var stack = player.getItemInHand(hand);
			if (!player.hasEffect(PandaTransformation.EFFECT) || !stack.is(net.minecraft.world.item.Items.BAMBOO) || !player.canEat(false)) return net.minecraft.world.InteractionResult.PASS;
			if (!level.isClientSide()) {
				player.getFoodData().eat(2, 0.3F);
				stack.consume(1, player);
				player.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
			}
			return net.minecraft.world.InteractionResult.SUCCESS;
		});
		WitherTransformation.EFFECT.value(); WardenTransformation.EFFECT.value();
		ModItems.init();
		PayloadTypeRegistry.serverboundPlay().register(ShootDragonFire.TYPE, ShootDragonFire.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(StartTransformationFlight.TYPE, StartTransformationFlight.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(StartTransformationFlight.TYPE, (payload, context) -> {
			var player = context.player();
			if (!player.isAlive() || player.isSpectator() || player.isPassenger()
				|| !(player.hasEffect(DragonTransformation.EFFECT) || player.hasEffect(WitherTransformation.EFFECT) || player.hasEffect(ParrotTransformation.EFFECT))) return;
			player.getAbilities().mayfly = true;
			player.getAbilities().flying = true;
			if (player.onGround()) player.jumpFromGround();
			player.onUpdateAbilities();
		});
		PayloadTypeRegistry.serverboundPlay().register(ShootWitherSkull.TYPE, ShootWitherSkull.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SonicAttack.TYPE, SonicAttack.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SonicAttack.TYPE, (payload, context) -> {
            var player = context.player();
            if (!player.isAlive() || player.isSpectator() || !player.hasEffect(WardenTransformation.EFFECT)) return;
            int last = SONIC_SHOTS.getOrDefault(player, -100);
            if (player.tickCount - last < 60) return;
            SONIC_SHOTS.put(player, player.tickCount);
            var level = (net.minecraft.server.level.ServerLevel) player.level();
            var direction = player.getLookAngle();
            var start = player.position().add(0, 1.6, 0);
            var end = start.add(direction.scale(15));
            var hit = level.clip(new net.minecraft.world.level.ClipContext(start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            double range = start.distanceTo(hit.getLocation());
            for (int i = 1; i <= (int) range; i++) {
                var point = start.add(direction.scale(i));
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            }
            for (var target : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().expandTowards(direction.scale(range)).inflate(1.0), e -> e != player && e.isAlive())) {
                var delta = target.getBoundingBox().getCenter().subtract(start);
                double along = delta.dot(direction);
                if (along >= 0 && along <= range && delta.subtract(direction.scale(along)).lengthSqr() <= 2.25) {
                    target.hurtServer(level, player.damageSources().sonicBoom(player), 10.0F);
                    target.push(direction.x * 2.5, 0.5 + direction.y, direction.z * 2.5);
                }
            }
        });
		ServerPlayNetworking.registerGlobalReceiver(ShootWitherSkull.TYPE, (payload, context) -> {
			var player = context.player();
			if (!player.isAlive() || player.isSpectator() || !player.hasEffect(WitherTransformation.EFFECT)) return;
			int last = WITHER_SHOTS.getOrDefault(player, -100);
			if (player.tickCount - last < 10) return;
			WITHER_SHOTS.put(player, player.tickCount);
			var direction = player.getLookAngle();
			var skull = new WitherSkull(player.level(), player, direction);
			skull.setPos(player.getEyePosition().add(direction.scale(1.0)));
			player.level().addFreshEntity(skull);
		});
		ServerPlayNetworking.registerGlobalReceiver(ShootDragonFire.TYPE, (payload, context) -> {
			var player = context.player();
			if (player.getVehicle() instanceof FireDragon dragon && dragon.getControllingPassenger() == player) {
				dragon.shootForRider(player);
			} else if (player.isAlive() && !player.isSpectator() && player.hasEffect(DragonTransformation.EFFECT)) {
				int last = DRAGON_SHOTS.getOrDefault(player, -100);
				if (player.tickCount - last < 20) return;
				DRAGON_SHOTS.put(player, player.tickCount);
				var direction = player.getLookAngle();
				var fireball = new cz.vincik.dracilektvar.entity.GreenFireball(player.level(), player, direction);
				fireball.setPos(player.getEyePosition().add(direction.scale(1.5)));
				player.level().addFreshEntity(fireball);
				player.playSound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_SHOOT, 1.0F, 1.0F);
			}
		});

		LOGGER.info("DraÄÃ­ lektvar je naÄtenÃ½! (Dragon Potion mod loaded)");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
