# Dračí lektvar (Dragon Potion) 🐉🧪

A Minecraft mod made by Vincik.

| | |
|---|---|
| Minecraft | 26.4.1 (Java Edition) |
| Mod loader | Fabric (loader 0.20.1, Fabric API 0.170.0) |
| Java | JDK 25 (Eclipse Temurin) |

## How to play the mod while working on it

Open a terminal in this folder and run:

```
.\gradlew.bat runClient
```

A special test copy of Minecraft opens with the mod already loaded.
It does **not** touch your normal worlds. Its worlds and settings are kept in the `run/` folder.

Change some code, close the game, and run the command again to see the change.

## How to build the mod file

```
.\gradlew.bat build
```

The finished mod is `build/libs/draci_lektvar-0.1.0.jar`.
To play it in the normal game, install Fabric for Minecraft 26.4.1, then put that jar
and the Fabric API jar into the `mods` folder.

## Where things live

| What | Where |
|---|---|
| Main mod code | `src/main/java/cz/vincik/dracilektvar/DraciLektvar.java` |
| Client-only code (rendering, keys) | `src/client/java/cz/vincik/dracilektvar/client/` |
| Textures, names, models | `src/main/resources/assets/draci_lektvar/` |
| Recipes, loot, and other data | `src/main/resources/data/draci_lektvar/` |
| Versions | `gradle.properties` |

Fabric docs: https://docs.fabricmc.net/
