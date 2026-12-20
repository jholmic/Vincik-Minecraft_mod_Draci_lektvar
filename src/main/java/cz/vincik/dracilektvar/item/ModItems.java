package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.entity.ModEntities;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** All items added by the mod. */
public final class ModItems {
	/** Throw it: a baby Fire Dragon hatches and becomes your pet. */
	public static final Item FIRE_DRAGON_EGG = register("fire_dragon_egg", FireDragonEggItem::new,
		new Item.Properties().stacksTo(16));

	/** Normal creative-mode spawn egg: spawns a wild, full-grown (dangerous!) Fire Dragon. */
	public static final Item FIRE_DRAGON_SPAWN_EGG = register("fire_dragon_spawn_egg", SpawnEggItem::new,
		new Item.Properties().spawns(ModEntities.FIRE_DRAGON));

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DraciLektvar.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> {
			output.accept(FIRE_DRAGON_EGG);
			output.accept(FIRE_DRAGON_SPAWN_EGG);
		});
	}

	private ModItems() {
	}
}
