package cz.vincik.dracilektvar;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Persistent per-chunk provenance for logs produced by sapling growth. */
public final class GrownTreeLogs {
    private static final AttachmentType<List<Long>> LOGS = AttachmentRegistry.createPersistent(
        DraciLektvar.id("grown_tree_logs"), Codec.LONG.listOf());
    private static final ThreadLocal<List<BlockPos>> GROWING = new ThreadLocal<>();

    public static void init() { }
    public static void begin() { GROWING.set(new ArrayList<>()); }
    public static void capture(BlockPos pos) {
        List<BlockPos> positions = GROWING.get();
        if (positions != null) positions.add(pos.immutable());
    }
    public static void finish(ServerLevel level, boolean success) {
        List<BlockPos> positions = GROWING.get();
        GROWING.remove();
        if (!success || positions == null) return;
        for (BlockPos pos : positions) if (level.hasChunkAt(pos)
            && level.getBlockState(pos).is(net.minecraft.tags.BlockTags.LOGS)) mark(level, pos);
    }
    private static AttachmentTarget target(ServerLevel level, BlockPos pos) {
        return (AttachmentTarget) level.getChunkAt(pos);
    }
    public static boolean contains(ServerLevel level, BlockPos pos) {
        List<Long> values = target(level, pos).getAttached(LOGS);
        return values != null && values.contains(pos.asLong());
    }
    private static void mark(ServerLevel level, BlockPos pos) {
        AttachmentTarget target = target(level, pos);
        List<Long> old = target.getAttached(LOGS);
        if (old != null && old.contains(pos.asLong())) return;
        List<Long> next = old == null ? new ArrayList<>() : new ArrayList<>(old);
        next.add(pos.asLong());
        target.setAttached(LOGS, List.copyOf(next));
    }
    public static void forget(AttachmentTarget chunk, BlockPos pos) {
        List<Long> old = chunk.getAttached(LOGS);
        if (old == null || !old.contains(pos.asLong())) return;
        List<Long> next = new ArrayList<>(old);
        next.remove(pos.asLong());
        if (next.isEmpty()) chunk.removeAttached(LOGS); else chunk.setAttached(LOGS, List.copyOf(next));
    }
    private GrownTreeLogs() { }
}
