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
	public static final Item ROCKET_AMMO = register("rocket_ammo", Item::new, new Item.Properties());
	public static final Item ROCKET_LAUNCHER = register("rocket_launcher", RocketLauncherItem::new, new Item.Properties().stacksTo(1));
	public static final Item STRONG_TNT = register("strong_tnt", p -> new net.minecraft.world.item.BlockItem(ModEntities.STRONG_TNT, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item HELICOPTER = register("helicopter", HelicopterItem::new, new Item.Properties().stacksTo(1));
	    public static final Item[] CARS = registerCars();
    private static Item[] registerCars() {
        Item[] items = new Item[16];
        for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
            int id = color.getId(); items[id] = register("car_" + color.getName(), p -> new CarItem(p, id), new Item.Properties().stacksTo(1));
        }
        return items;
    }
	public static final Item[] AIRPLANES = registerAirplanes();
	private static Item[] registerAirplanes() {
		Item[] items = new Item[16];
		for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
			int id = color.getId(); items[id] = register("airplane_" + color.getName(), p -> new AirplaneItem(p, id), new Item.Properties().stacksTo(1));
		}
		return items;
	}
	public static final Item PUMA_SPAWN_EGG = register("puma_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.PUMA));
	public static final Item SAILBOAT = register("sailboat", net.minecraft.world.item.BoatItem::new, new Item.Properties().stacksTo(1).spawns(ModEntities.SAILBOAT));
	public static final Item MONKEY_SPAWN_EGG = register("monkey_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.MONKEY));
	public static final Item FOUNTAIN = register("fountain", p -> new net.minecraft.world.item.BlockItem(cz.vincik.dracilektvar.block.Fountain.BLOCK, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item AMETHYST_INGOT = register("amethyst_ingot", Item::new, new Item.Properties());
	public static final Item AMETHYST_HELMET = register("amethyst_helmet", Item::new, new Item.Properties().humanoidArmor(AmethystArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.HELMET).durability(1253));
	public static final Item AMETHYST_CHESTPLATE = register("amethyst_chestplate", Item::new, new Item.Properties().humanoidArmor(AmethystArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).durability(2130));
	public static final Item AMETHYST_LEGGINGS = register("amethyst_leggings", Item::new, new Item.Properties().humanoidArmor(AmethystArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).durability(1953));
	public static final Item AMETHYST_BOOTS = register("amethyst_boots", Item::new, new Item.Properties().humanoidArmor(AmethystArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.BOOTS).durability(1121));
	public static final Item AMETHYST_SWORD = register("amethyst_sword", Item::new, new Item.Properties().sword(AmethystArmor.TOOL, 9.0F, -2.4F));
	public static final Item AMETHYST_AXE = register("amethyst_axe", Item::new, new Item.Properties().axe(AmethystArmor.TOOL, 11.0F, 6.0F));
	public static final Item AMETHYST_PICKAXE = register("amethyst_pickaxe", Item::new, new Item.Properties().pickaxe(AmethystArmor.TOOL, 1.0F, -2.8F));
	public static final Item AMETHYST_SHOVEL = register("amethyst_shovel", Item::new, new Item.Properties().shovel(AmethystArmor.TOOL, 1.5F, -3.0F));
	public static final Item ELEPHANT_SPAWN_EGG = register("elephant_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.ELEPHANT));
	public static final Item AK_AMMO = register("ak_ammo", Item::new, new Item.Properties());
	public static final Item AK = register("ak", SniperRifleItem::new, new Item.Properties().stacksTo(1));
	public static final Item SCOPED_AK = register("scoped_ak", SniperRifleItem::new, new Item.Properties().stacksTo(1));
	public static final Item GUN_WORKBENCH = register("gun_workbench", p -> new net.minecraft.world.item.BlockItem(cz.vincik.dracilektvar.block.GunWorkbench.BLOCK, p), new Item.Properties().useBlockDescriptionPrefix());
	public static final Item GIRAFFE_SPAWN_EGG = register("giraffe_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.GIRAFFE));
	public static final Item ZEBRA_SPAWN_EGG = register("zebra_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.ZEBRA));
	public static final Item GLOCK_AMMO = register("glock_ammo", Item::new, new Item.Properties());
	public static final Item GLOCK = register("glock", SniperRifleItem::new, new Item.Properties().stacksTo(1));
	public static final Item SCOPED_GLOCK = register("scoped_glock", SniperRifleItem::new, new Item.Properties().stacksTo(1));
    public static final Item SNIPER_AMMO = register("sniper_ammo", Item::new, new Item.Properties());
    public static final Item SNIPER_SCOPE = register("sniper_scope", Item::new, new Item.Properties());
    public static final Item SNIPER_RIFLE = register("sniper_rifle", SniperRifleItem::new, new Item.Properties().stacksTo(1));
    public static final Item SCOPED_SNIPER_RIFLE = register("scoped_sniper_rifle", SniperRifleItem::new, new Item.Properties().stacksTo(1));
    public static final Item WHITE_INGOT = register("white_ingot", Item::new, new Item.Properties().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final Item WHITE_HELMET = register("white_helmet", Item::new, new Item.Properties().humanoidArmor(WhiteArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.HELMET));
    public static final Item WHITE_CHESTPLATE = register("white_chestplate", Item::new, new Item.Properties().humanoidArmor(WhiteArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE));
    public static final Item WHITE_LEGGINGS = register("white_leggings", Item::new, new Item.Properties().humanoidArmor(WhiteArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.LEGGINGS));
    public static final Item WHITE_BOOTS = register("white_boots", Item::new, new Item.Properties().humanoidArmor(WhiteArmor.MATERIAL, net.minecraft.world.item.equipment.ArmorType.BOOTS));
    public static final Item TIGER_SPAWN_EGG = register("tiger_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.TIGER));
    public static final Item LION_SPAWN_EGG = register("lion_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.LION));
    public static final Item SEAL_SPAWN_EGG = register("seal_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.SEAL));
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
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(ROCKET_LAUNCHER); output.accept(ROCKET_AMMO); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> output.accept(STRONG_TNT));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(HELICOPTER));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> { for (Item car : CARS) output.accept(car); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> { for (Item plane : AIRPLANES) output.accept(plane); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(SAILBOAT));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> output.accept(FOUNTAIN));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> output.accept(AMETHYST_INGOT));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(AMETHYST_HELMET); output.accept(AMETHYST_CHESTPLATE); output.accept(AMETHYST_LEGGINGS); output.accept(AMETHYST_BOOTS); output.accept(AMETHYST_SWORD); output.accept(AMETHYST_AXE); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> { output.accept(AMETHYST_PICKAXE); output.accept(AMETHYST_SHOVEL); output.accept(AMETHYST_AXE); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(AK); output.accept(SCOPED_AK); output.accept(AK_AMMO); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> output.accept(GUN_WORKBENCH));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(GLOCK); output.accept(SCOPED_GLOCK); output.accept(GLOCK_AMMO); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(SNIPER_RIFLE); output.accept(SCOPED_SNIPER_RIFLE); output.accept(SNIPER_SCOPE); output.accept(SNIPER_AMMO); });
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> output.accept(WHITE_INGOT));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> { output.accept(WHITE_HELMET); output.accept(WHITE_CHESTPLATE); output.accept(WHITE_LEGGINGS); output.accept(WHITE_BOOTS); });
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
			output.accept(PUMA_SPAWN_EGG);
			output.accept(MONKEY_SPAWN_EGG);
			output.accept(ELEPHANT_SPAWN_EGG);
			output.accept(GIRAFFE_SPAWN_EGG);
			output.accept(ZEBRA_SPAWN_EGG);
			output.accept(FIRE_DRAGON_EGG);
			output.accept(FIRE_DRAGON_SPAWN_EGG);
			output.accept(SEAL_SPAWN_EGG);
			output.accept(LION_SPAWN_EGG);
			output.accept(TIGER_SPAWN_EGG);
		});
	}

	private ModItems() {
	}
}
