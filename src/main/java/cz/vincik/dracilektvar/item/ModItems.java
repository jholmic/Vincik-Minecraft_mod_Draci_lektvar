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
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumables;

/** All items added by the mod. */
public final class ModItems {
    public static final Item FIRE_EYE = register("fire_eye", FireEyeItem::new, new Item.Properties());
	public static final Item DOLPHIN_POTION = register("dolphin_potion", DolphinPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item PANDA_POTION = register("panda_potion", PandaPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item PARROT_POTION = register("parrot_potion", ParrotPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item DRAGON_POTION = register("dragon_potion", DragonPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item LARGE_POTION = register("large_potion", LargePotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item WARDEN_POTION = register("warden_potion", WardenPotionItem::new, new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE)); public static final Item WITHER_POTION = register("wither_potion", WitherPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item SMALL_POTION = register("small_potion", SmallPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item SPIDER_POTION = register("spider_potion", SpiderPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final Item CHICKEN_POTION = register("chicken_potion", ChickenPotionItem::new,
		new Item.Properties().stacksTo(1).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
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
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(output -> {
			output.accept(CHICKEN_POTION);
			output.accept(SPIDER_POTION);
			output.accept(SMALL_POTION);
			output.accept(LARGE_POTION);
			output.accept(DRAGON_POTION);
			output.accept(PARROT_POTION);
			output.accept(PANDA_POTION);
			output.accept(DOLPHIN_POTION);
			output.accept(WITHER_POTION); output.accept(WARDEN_POTION);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(FIRE_EYE));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> {
			output.accept(FIRE_DRAGON_EGG);
			output.accept(FIRE_DRAGON_SPAWN_EGG);
		});
	}

	private ModItems() {
	}
}
