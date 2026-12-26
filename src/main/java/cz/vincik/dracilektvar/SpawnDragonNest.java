package cz.vincik.dracilektvar;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.storage.LevelResource;

/** Places one discoverable nest in a new world, once, near the first player's spawn. */
public final class SpawnDragonNest {
    private static final TagKey<Biome> MEADOWS = TagKey.create(Registries.BIOME, DraciLektvar.id("dragon_nest_meadow"));
    private SpawnDragonNest() { }

    private static int surfaceHeight(ServerLevel level, int x, int z) {
        return level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerLevel level = server.overworld();
            // Never insert structures into an existing played world or on later logins.
            if (level.getGameTime() > 200 || handler.player.level() != level) return;
            Path marker = server.getWorldPath(LevelResource.ROOT).resolve("draci_lektvar_spawn_nest.txt");
            Path playerData = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
            if (Files.exists(marker)) return;
            try {
                if (Files.isDirectory(playerData)) {
                    try (var files = Files.list(playerData)) {
                        if (files.anyMatch(p -> p.getFileName().toString().endsWith(".dat"))) return;
                    }
                }
                var template = level.getStructureTemplateManager().get(DraciLektvar.id("dragon_nest"));
                if (template.isEmpty()) {
                    DraciLektvar.LOGGER.error("Spawn dragon nest template is missing");
                    return;
                }
                BlockPos spawn = handler.player.blockPosition();
                BlockPos best = null;
                int bestScore = Integer.MAX_VALUE;
                // Check nearby meadow chunks, preferring flat ground and keeping clear of the spawn itself.
                for (int dx = -128; dx <= 128; dx += 16) {
                    for (int dz = -128; dz <= 128; dz += 16) {
                        int dist2 = dx * dx + dz * dz;
                        if (dist2 < 64 * 64 || dist2 > 128 * 128) continue;
                        int cx = spawn.getX() + dx, cz = spawn.getZ() + dz;
                        int y = surfaceHeight(level, cx, cz);
                        if (!level.getBiome(new BlockPos(cx, y, cz)).is(MEADOWS)) continue;
                        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
                        for (int ox : new int[]{-15, 0, 15}) for (int oz : new int[]{-14, 0, 14}) {
                            int h = surfaceHeight(level, cx + ox, cz + oz);
                            min = Math.min(min, h); max = Math.max(max, h);
                        }
                        int score = dist2 + (max - min) * (max - min) * 512;
                        if (score < bestScore) { bestScore = score; best = new BlockPos(cx - 16, y, cz - 14); }
                    }
                }
                if (best == null) {
                    int x = spawn.getX() + 80, z = spawn.getZ();
                    best = new BlockPos(x - 16, surfaceHeight(level, x, z), z - 14);
                }
                var settings = new StructurePlaceSettings().setIgnoreEntities(false);
                if (template.get().placeInWorld(level, best, best, settings, level.getRandom(), 2)) {
                    Files.writeString(marker, best.getX() + " " + best.getY() + " " + best.getZ() + "\n");
                    DraciLektvar.LOGGER.info("Placed spawn dragon nest at {}", best);
                } else {
                    DraciLektvar.LOGGER.error("Failed to place spawn dragon nest at {}", best);
                }
            } catch (IOException | RuntimeException e) {
                DraciLektvar.LOGGER.error("Could not place spawn dragon nest", e);
            }
        });
    }
}
