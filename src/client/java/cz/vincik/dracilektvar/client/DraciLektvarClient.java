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
	@Override
	public void onInitializeClient() {
		var shootKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.draci_lektvar.shoot_fire_h", InputConstants.KEY_H, KeyMapping.Category.MISC));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (shootKey.consumeClick()) {
				if (client.player != null && (client.player.getVehicle() instanceof FireDragon || client.player.hasEffect(cz.vincik.dracilektvar.DragonTransformation.EFFECT))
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
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GREEN_FIREBALL,
			context -> new ThrownItemRenderer<>(context, 3.0F, true));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRE_DRAGON_EGG, ThrownItemRenderer::new);
	}
}
