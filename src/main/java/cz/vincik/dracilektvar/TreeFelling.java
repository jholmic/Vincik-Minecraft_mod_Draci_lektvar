package cz.vincik.dracilektvar;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;

/** Fells a bounded connected tree without treating player-placed leaves as foliage. */
public final class TreeFelling {
    private static boolean felling;
    private static final int MAX_LOGS = 4096;
    private static final int MAX_LEAVES = 8192;
    private static final WeakHashMap<ServerPlayer, Start> STARTS = new WeakHashMap<>();
    private static final ArrayDeque<Runnable> PENDING = new ArrayDeque<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            while (!PENDING.isEmpty()) PENDING.removeFirst().run();
        });
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!felling && world instanceof ServerLevel level && player instanceof ServerPlayer serverPlayer) {
                STARTS.remove(serverPlayer);
                if (player.isShiftKeyDown() && state.is(BlockTags.LOGS) && GrownTreeLogs.contains(level, pos)) {
                    ItemStack tool = player.getMainHandItem();
                    STARTS.put(serverPlayer, new Start(pos.immutable(), tool, tool.isDamageableItem()));
                }
            }
            return true;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, start, broken, blockEntity) -> {
            if (felling || !(world instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) return;
            Start original = STARTS.remove(serverPlayer);
            if (original == null || !original.pos.equals(start) || !broken.is(BlockTags.LOGS)) return;
            BlockPos root = start.immutable();
            PENDING.addLast(() -> {
                if (!serverPlayer.isAlive() || serverPlayer.level() != level) return;
                felling = true;
                try { fell(level, serverPlayer, root, original); }
                finally { felling = false; }
            });
        });
    }

    private static boolean naturalLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
            && !state.getValue(LeavesBlock.PERSISTENT);
    }

    private static void fell(ServerLevel level, ServerPlayer player, BlockPos start, Start original) {
        Set<BlockPos> logs = new HashSet<>();
        List<BlockPos> order = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        logs.add(start); order.add(start); queue.add(start);
        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos pos = queue.removeFirst();
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                BlockPos next = pos.offset(dx, dy, dz);
                if (!level.hasChunkAt(next)) continue;
                BlockState state = level.getBlockState(next);
                if (state.is(BlockTags.LOGS) && GrownTreeLogs.contains(level, next) && logs.add(next)) {
                    order.add(next); queue.addLast(next);
                }
            }
        }

        // Use the ordinary player breaking path for permissions, tool wear and drops.
        for (BlockPos pos : order) if (!pos.equals(start) && level.getBlockState(pos).is(BlockTags.LOGS)) {
            if (original.damageable && (original.tool.isEmpty() || player.getMainHandItem() != original.tool)) break;
            player.gameMode.destroyBlock(pos);
        }

        // Follow at most six leaf blocks from the felled logs, as vanilla leaves do.
        Set<BlockPos> leaves = new HashSet<>();
        ArrayDeque<LeafStep> foliage = new ArrayDeque<>();
        for (BlockPos pos : logs) if (!level.getBlockState(pos).is(BlockTags.LOGS)) {
            foliage.add(new LeafStep(pos, 0));
        }
        while (!foliage.isEmpty() && leaves.size() < MAX_LEAVES) {
            LeafStep step = foliage.removeFirst();
            if (step.distance >= 6) continue;
            for (Direction direction : Direction.values()) {
                BlockPos next = step.pos.relative(direction);
                if (level.hasChunkAt(next) && naturalLeaf(level.getBlockState(next)) && leaves.add(next)) {
                    foliage.addLast(new LeafStep(next, step.distance + 1));
                }
            }
        }
        // Keep leaves still supported by a nearby living tree or an unbroken log.
        Set<BlockPos> supported = new HashSet<>();
        ArrayDeque<LeafStep> supportQueue = new ArrayDeque<>();
        for (BlockPos leaf : leaves) for (Direction direction : Direction.values()) {
            BlockPos neighbor = leaf.relative(direction);
            if (level.hasChunkAt(neighbor) && level.getBlockState(neighbor).is(BlockTags.LOGS) && supported.add(leaf)) {
                supportQueue.addLast(new LeafStep(leaf, 1));
            }
        }
        while (!supportQueue.isEmpty()) {
            LeafStep step = supportQueue.removeFirst();
            if (step.distance >= 6) continue;
            for (Direction direction : Direction.values()) {
                BlockPos next = step.pos.relative(direction);
                if (leaves.contains(next) && supported.add(next)) supportQueue.addLast(new LeafStep(next, step.distance + 1));
            }
        }
        for (BlockPos leaf : leaves) if (!supported.contains(leaf) && naturalLeaf(level.getBlockState(leaf))) {
            BlockState state = level.getBlockState(leaf);
            if (PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, leaf, state, null)) {
                level.destroyBlock(leaf, true);
            }
        }
    }

    private record LeafStep(BlockPos pos, int distance) { }
    private record Start(BlockPos pos, ItemStack tool, boolean damageable) { }
    private TreeFelling() { }
}
