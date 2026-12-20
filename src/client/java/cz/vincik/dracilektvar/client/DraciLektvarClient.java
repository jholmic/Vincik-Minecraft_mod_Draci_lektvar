package cz.vincik.dracilektvar.client;

import cz.vincik.dracilektvar.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class DraciLektvarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// tell the game how to draw our entities
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRE_DRAGON, FireDragonRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GREEN_FIREBALL,
			context -> new ThrownItemRenderer<>(context, 3.0F, true));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRE_DRAGON_EGG, ThrownItemRenderer::new);
	}
}
