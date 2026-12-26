package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.DraciLektvar;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

/** Prefetches nearest nests incrementally, avoiding long server stalls. */
public final class FireEyeSearch {
    private static final long RANGE_SQUARED = 10000L * 10000L;
    private static final String[] SETS = {"dragon_nest_desert", "dragon_nest_forest", "dragon_nest_meadow"};
    private static final Map<UUID, Search> SEARCHES = new HashMap<>();
    private static final Map<UUID, CachedNest> CACHE = new HashMap<>();
    private record Candidate(ChunkPos chunk, RandomSpreadStructurePlacement placement, Structure structure, BlockPos position, long distance) { }
    private record CachedNest(ServerLevel level, BlockPos origin, BlockPos target, double uncheckedDistance, int expiresAt) {
        boolean valid(ServerLevel currentLevel, BlockPos current, int tick) {
            if (level != currentLevel || tick > expiresAt) return false;
            double moved = Math.sqrt(distanceSquared(origin, current));
            if (target == null) return moved == 0.0;
            // Every unchecked candidate is at least uncheckedDistance away from origin.
            // The triangle inequality proves the cached target remains the nearest.
            return Math.sqrt(distanceSquared(current, target)) + moved <= uncheckedDistance
                && distanceSquared(current, target) <= RANGE_SQUARED;
        }
    }
    private static final class Search {
        final ServerLevel level; final BlockPos origin; final List<Candidate> candidates; final BlockPos startingNest;
        InteractionHand pendingHand; int index;
        Search(ServerLevel level, BlockPos origin, List<Candidate> candidates, BlockPos startingNest) {
            this.level = level; this.origin = origin; this.candidates = candidates; this.startingNest = startingNest;
        }
    }
    private FireEyeSearch() { }
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(FireEyeSearch::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            if (player.level().dimension() == Level.OVERWORLD) prefetch(player.level(), player);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> { SEARCHES.clear(); CACHE.clear(); });
    }
    public static void prefetch(ServerLevel level, ServerPlayer player) {
        UUID uuid = player.getUUID();
        CachedNest cached = CACHE.get(uuid);
        if (cached != null && cached.valid(level, spawnPosition(level), level.getServer().getTickCount())) return;
        Search active = SEARCHES.get(uuid);
        if (active == null || active.level != level || !active.origin.equals(spawnPosition(level))) {
            Search fresh = createSearch(level, spawnPosition(level));
            if (active != null && active.level == level) fresh.pendingHand = active.pendingHand;
            SEARCHES.put(uuid, fresh);
            DraciLektvar.LOGGER.info("Fire Eye search started near {} with {} candidates", fresh.origin, fresh.candidates.size());
        }
    }
    public static void start(ServerLevel level, ServerPlayer player, InteractionHand hand) {
        UUID uuid = player.getUUID();
        CachedNest cached = CACHE.get(uuid);
        if (cached != null && cached.valid(level, spawnPosition(level), level.getServer().getTickCount())) {
            if (cached.target == null) player.sendSystemMessage(Component.translatable("message.draci_lektvar.fire_eye.not_found"));
            else launch(level, player, hand, cached.target);
            return;
        }
        prefetch(level, player);
        Search search = SEARCHES.get(uuid);
        if (search != null) search.pendingHand = hand;
        player.sendSystemMessage(Component.translatable("message.draci_lektvar.fire_eye.searching"));
    }
    private static Search createSearch(ServerLevel level, BlockPos origin) {
        var generatorState = level.getChunkSource().getGeneratorState();
        var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
        var candidates = new ArrayList<Candidate>();
        long enabledNestSets = generatorState.possibleStructureSets().stream()
            .filter(holder -> holder.unwrapKey().map(key -> key.identifier().getNamespace().equals(DraciLektvar.MOD_ID)
                && key.identifier().getPath().startsWith("dragon_nest_")).orElse(false)).count();
        DraciLektvar.LOGGER.info("Fire Eye: {} nest structure sets enabled for this world", enabledNestSets);
        int minChunkX = Math.floorDiv(origin.getX() - 10000, 16), maxChunkX = Math.floorDiv(origin.getX() + 10000, 16);
        int minChunkZ = Math.floorDiv(origin.getZ() - 10000, 16), maxChunkZ = Math.floorDiv(origin.getZ() + 10000, 16);
        for (String id : SETS) {
            var set = registry.getValue(DraciLektvar.id(id));
            if (set == null || !(set.placement() instanceof RandomSpreadStructurePlacement placement)) continue;
            int spacing = placement.spacing();
            for (int rx = Math.floorDiv(minChunkX, spacing); rx <= Math.floorDiv(maxChunkX, spacing); rx++) {
                for (int rz = Math.floorDiv(minChunkZ, spacing); rz <= Math.floorDiv(maxChunkZ, spacing); rz++) {
                    ChunkPos chunk = placement.getPotentialStructureChunk(level.getSeed(), rx * spacing, rz * spacing);
                    BlockPos pos = placement.getLocatePos(chunk);
                    long distance = distanceSquared(origin, pos);
                    if (distance > RANGE_SQUARED || !placement.isStructureChunk(generatorState, chunk.x(), chunk.z())) continue;
                    for (var entry : set.structures()) candidates.add(new Candidate(chunk, placement, entry.structure().value(), pos, distance));
                }
            }
        }
        candidates.sort(Comparator.comparingLong(Candidate::distance));
        BlockPos startingNest = null;
        try {
            var marker = level.getServer().getWorldPath(LevelResource.ROOT).resolve("draci_lektvar_spawn_nest.txt");
            if (Files.isRegularFile(marker)) {
                String[] parts = Files.readString(marker).trim().split("\\s+");
                if (parts.length == 3) {
                    var nest = new BlockPos(Integer.parseInt(parts[0]) + 16, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]) + 14);
                    if (nest.getY() > level.getMinY() && distanceSquared(origin, nest) <= RANGE_SQUARED) startingNest = nest;
                }
            }
        } catch (Exception e) { DraciLektvar.LOGGER.warn("Could not read the starting nest position", e); }
        return new Search(level, origin, candidates, startingNest);
    }
    private static void tick(MinecraftServer server) {
        List<Runnable> restarts = new ArrayList<>();
        Iterator<Map.Entry<UUID, Search>> it = SEARCHES.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next(); Search search = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.level() != search.level || !player.isAlive()) { it.remove(); CACHE.remove(entry.getKey()); continue; }
            try {
                Candidate next = search.index < search.candidates.size() ? search.candidates.get(search.index) : null;
                BlockPos result = null; boolean complete = false;
                if (search.startingNest != null && (next == null || next.distance() >= distanceSquared(search.origin, search.startingNest))) {
                    result = search.startingNest; complete = true;
                } else if (next == null) {
                    complete = true;
                } else {
                    search.index++;
                    var status = search.level.structureManager().checkStructurePresence(next.chunk(), next.structure(), next.placement(), false);
                    boolean present = status == StructureCheckResult.START_PRESENT;
                    if (status == StructureCheckResult.CHUNK_LOAD_NEEDED) {
                        var chunk = search.level.getChunk(next.chunk().x(), next.chunk().z(), ChunkStatus.STRUCTURE_STARTS);
                        present = search.level.structureManager().getStartForStructure(next.structure(), chunk) != null;
                    }
                    if (search.index % 100 == 0) DraciLektvar.LOGGER.info("Fire Eye checked {} candidates; last result {}", search.index, status);
                    if (present) { result = next.position(); complete = true; }
                }
                if (!complete) continue;
                double unchecked = search.index < search.candidates.size() ? Math.sqrt(search.candidates.get(search.index).distance()) : 10000.0;
                if (search.startingNest != null && !search.startingNest.equals(result)) unchecked = Math.min(unchecked, Math.sqrt(distanceSquared(search.origin, search.startingNest)));
                CachedNest cached = new CachedNest(search.level, search.origin, result, unchecked, server.getTickCount() + 6000);
                CACHE.put(entry.getKey(), cached); it.remove();
                DraciLektvar.LOGGER.info("Fire Eye search finished after {} candidates; nest {}", search.index, result);
                if (search.pendingHand != null && player.getItemInHand(search.pendingHand).is(ModItems.FIRE_EYE)) {
                    if (!cached.valid(search.level, spawnPosition(search.level), server.getTickCount())) {
                        InteractionHand hand = search.pendingHand;
                        restarts.add(() -> start(search.level, player, hand));
                    } else if (result == null) player.sendSystemMessage(Component.translatable("message.draci_lektvar.fire_eye.not_found"));
                    else launch(search.level, player, search.pendingHand, result);
                }
            } catch (Exception ex) {
                DraciLektvar.LOGGER.error("Fire Eye search failed", ex);
                if (search.pendingHand != null) player.sendSystemMessage(Component.translatable("message.draci_lektvar.fire_eye.error"));
                it.remove();
            }
        }
        for (Runnable restart : restarts) restart.run();
        CACHE.keySet().removeIf(uuid -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            return player == null || player.level().dimension() != Level.OVERWORLD;
        });
        if (server.getTickCount() % 10 == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isAlive() && player.level().dimension() == Level.OVERWORLD) prefetch(player.level(), player);
            }
        }
    }
    private static void launch(ServerLevel level, ServerPlayer player, InteractionHand hand, BlockPos target) {
        var eye = new EyeOfEnder(level, player.getX(), player.getY(0.5D), player.getZ());
        eye.setItem(player.getItemInHand(hand)); eye.signalTo(Vec3.atCenterOf(target));
        if (!level.addFreshEntity(eye)) return;
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 1.0F, 0.7F);
        player.getItemInHand(hand).consume(1, player);
    }
    private static BlockPos spawnPosition(ServerLevel level) {
        return level.getRespawnData().pos();
    }
    private static long distanceSquared(BlockPos a, BlockPos b) {
        long dx = (long) a.getX() - b.getX(), dz = (long) a.getZ() - b.getZ(); return dx * dx + dz * dz;
    }
}
