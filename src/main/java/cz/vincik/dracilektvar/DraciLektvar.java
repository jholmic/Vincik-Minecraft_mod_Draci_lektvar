package cz.vincik.dracilektvar;

import cz.vincik.dracilektvar.entity.ModEntities;
import cz.vincik.dracilektvar.item.ModItems;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DraciLektvar implements ModInitializer {
	public static final String MOD_ID = "draci_lektvar";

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
		ModItems.init();

		LOGGER.info("Dračí lektvar je načtený! (Dragon Potion mod loaded)");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
