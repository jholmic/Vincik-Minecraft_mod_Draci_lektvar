package cz.vincik.dracilektvar;

import cz.vincik.dracilektvar.entity.ModEntities;
import cz.vincik.dracilektvar.entity.WhiteArmorLightBlock;
import cz.vincik.dracilektvar.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

/** Moving, short-lived sources use Minecraft's normal block-light propagation. */
public final class WhiteArmorLight {
    private static final Map<ServerLevel, Map<BlockPos, Long>> LEASES = new WeakHashMap<>();
    private WhiteArmorLight() { }
    public static boolean renewed(ServerLevel level, BlockPos pos) {
        var leases = LEASES.get(level);
        if (leases == null) return false;
        Long expiration = leases.get(pos);
        if (expiration == null || expiration < level.getGameTime()) { leases.remove(pos); return false; }
        return true;
    }
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 10 != 0) return;
            Map<ServerLevel, Map<BlockPos, Integer>> requested = new HashMap<>();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int pieces = pieces(player);
                if (pieces == 0 || !player.isAlive() || player.isSpectator()) continue;
                var level = player.level(); var positions = requested.computeIfAbsent(level, key -> new HashMap<>());
                BlockPos origin = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
                int light = pieces == 1 ? 6 : pieces == 2 ? 11 : 15;
                request(positions, origin, light);
                int offset = pieces == 3 ? 1 : pieces >= 4 ? 6 : 0;
                if (offset > 0) {
                    request(positions, origin.offset(offset, 0, 0), light); request(positions, origin.offset(-offset, 0, 0), light);
                    request(positions, origin.offset(0, offset, 0), light); request(positions, origin.offset(0, -offset, 0), light);
                    request(positions, origin.offset(0, 0, offset), light); request(positions, origin.offset(0, 0, -offset), light);
                }
            }
            if (server.getTickCount() % 200 == 0) {
                for (var entry : LEASES.entrySet()) {
                    long now = entry.getKey().getGameTime();
                    entry.getValue().entrySet().removeIf(lease -> lease.getValue() < now);
                }
            }
            for (var entry : requested.entrySet()) for (var point : entry.getValue().entrySet())
                place(entry.getKey(), point.getKey(), point.getValue());
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (var entry : LEASES.entrySet()) {
                ServerLevel level = entry.getKey();
                for (BlockPos pos : entry.getValue().keySet()) if (level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))
                    WhiteArmorLightBlock.removeLight(level, pos, level.getBlockState(pos));
            }
            LEASES.clear();
        });
    }
    private static int pieces(ServerPlayer p) {
        int result = 0;
        if (p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.WHITE_HELMET)) result++;
        if (p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.WHITE_CHESTPLATE)) result++;
        if (p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.WHITE_LEGGINGS)) result++;
        if (p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.WHITE_BOOTS)) result++;
        return result;
    }
    private static void request(Map<BlockPos, Integer> points, BlockPos pos, int level) { points.merge(pos, level, Math::max); }
    private static void place(ServerLevel level, BlockPos pos, int light) {
        if (!level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4) || pos.getY() < level.getMinY() || pos.getY() >= level.getMaxY()) return;
        var state = level.getBlockState(pos);
        boolean ours = state.is(ModEntities.WHITE_ARMOR_LIGHT);
        boolean water = state.is(Blocks.WATER) && state.getFluidState().isSource();
        if (!ours && !water && !state.is(Blocks.AIR) && !state.is(Blocks.CAVE_AIR)) return;
        boolean cave = ours ? state.getValue(WhiteArmorLightBlock.CAVE_AIR) : state.is(Blocks.CAVE_AIR);
        boolean wet = ours ? state.getValue(LightBlock.WATERLOGGED) : water;
        var desired = ModEntities.WHITE_ARMOR_LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, light)
            .setValue(LightBlock.WATERLOGGED, wet).setValue(WhiteArmorLightBlock.CAVE_AIR, cave);
        LEASES.computeIfAbsent(level, key -> new HashMap<>()).put(pos.immutable(), level.getGameTime() + 30);
        if (!state.equals(desired)) level.setBlock(pos, desired, 3);
        if (!ours) level.scheduleTick(pos, ModEntities.WHITE_ARMOR_LIGHT, 20);
    }
}