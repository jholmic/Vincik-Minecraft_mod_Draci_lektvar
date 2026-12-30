package cz.vincik.dracilektvar.client;

import cz.vincik.dracilektvar.entity.ModEntities;
import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.ShootDragonFire;
import cz.vincik.dracilektvar.entity.FireDragon;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import java.util.List;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class DraciLektvarClient implements ClientModInitializer {
	public static boolean sniperZoom = false;
	private static boolean holdingScopedWeapon(net.minecraft.world.entity.player.Player player) {
		return player != null && (player.getMainHandItem().is(cz.vincik.dracilektvar.item.ModItems.SCOPED_SNIPER_RIFLE)
			|| player.getMainHandItem().is(cz.vincik.dracilektvar.item.ModItems.SCOPED_GLOCK)
			|| player.getMainHandItem().is(cz.vincik.dracilektvar.item.ModItems.SCOPED_AK));
	}
	@Override
	public void onInitializeClient() {
		net.minecraft.core.Registry.register(BuiltInClientRegistries.MENU_SCREEN,
			net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(cz.vincik.dracilektvar.menu.FountainMenu.TYPE),
			(net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<cz.vincik.dracilektvar.menu.FountainMenu, FountainScreen>) FountainScreen::new);
		net.minecraft.core.Registry.register(BuiltInClientRegistries.MENU_SCREEN,
			net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(cz.vincik.dracilektvar.menu.GunWorkbenchMenu.TYPE),
			(net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<cz.vincik.dracilektvar.menu.GunWorkbenchMenu, GunWorkbenchScreen>) GunWorkbenchScreen::new);
		var shootKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.draci_lektvar.shoot_fire_h", InputConstants.KEY_H, KeyMapping.Category.MISC));
		var attachKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.draci_lektvar.attach_scope", InputConstants.KEY_K, KeyMapping.Category.MISC));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!holdingScopedWeapon(client.player)) sniperZoom = false;
			while (attachKey.consumeClick()) {
				if (client.player != null && ClientPlayNetworking.canSend(cz.vincik.dracilektvar.AttachSniperScope.TYPE)) ClientPlayNetworking.send(cz.vincik.dracilektvar.AttachSniperScope.INSTANCE);
			}
			while (shootKey.consumeClick()) {
				if (holdingScopedWeapon(client.player)) {
					sniperZoom = !sniperZoom;
				} else if (client.player != null && (client.player.getVehicle() instanceof FireDragon || client.player.hasEffect(cz.vincik.dracilektvar.DragonTransformation.EFFECT))
					&& ClientPlayNetworking.canSend(ShootDragonFire.TYPE)) {
					ClientPlayNetworking.send(ShootDragonFire.INSTANCE);
				}
			}
		});
		ParticleProviderRegistry.getInstance().register(DraciLektvar.GREEN_FLAME, sprites ->
			(type, level, x, y, z, vx, vy, vz, random) -> null);
		BlockColorRegistry.register(List.of((BlockTintSource) state -> 0xFF18FF18), ModEntities.GREEN_FIRE);
		// tell the game how to draw our entities
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRE_DRAGON, FireDragonRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SEAL, SealRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ZEBRA, ZebraRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GIRAFFE, GiraffeRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ELEPHANT, ElephantRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MONKEY, MonkeyRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SAILBOAT, SailboatRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CAR, CarRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.AIRPLANE, AirplaneRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HELICOPTER, HelicopterRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LION, LionRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PUMA, PumaRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.TIGER, TigerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GREEN_FIREBALL,
			context -> new ThrownItemRenderer<>(context, 3.0F, true));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRE_DRAGON_EGG, ThrownItemRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SNIPER_BULLET,
			context -> new ThrownItemRenderer<>(context, 0.35F, true));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ROCKET_PROJECTILE,
			context -> new ThrownItemRenderer<>(context, 0.8F, true));
	}
}
