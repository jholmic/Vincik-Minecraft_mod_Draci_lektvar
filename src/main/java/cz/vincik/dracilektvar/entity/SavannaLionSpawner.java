package cz.vincik.dracilektvar.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Gradually fills loaded savannas and oceans without loading distant chunks. */
public final class SavannaLionSpawner {
    private SavannaLionSpawner() { }
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 200 != 0) return;
            for (var player : server.getPlayerList().getPlayers()) {
                var level = player.level();
                if (level.dimension() != Level.OVERWORLD || !player.isAlive() || player.isSpectator()) continue;
                ensureLand(level, player, ModEntities.LION);
                ensureLand(level, player, ModEntities.TIGER);
                ensureLand(level, player, ModEntities.PUMA);
                ensureLand(level, player, ModEntities.ELEPHANT);
                ensureLand(level, player, ModEntities.GIRAFFE);
                ensureLand(level, player, ModEntities.ZEBRA);
                if (level.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN)) ensureSeals(level, player);
                ensureMonkeys(level, player);
            }
        });
    }
    private static void ensureMonkeys(ServerLevel level, ServerPlayer player) {
        if (level.getEntitiesOfClass(Monkey.class, player.getBoundingBox().inflate(48), e -> e.isAlive() && e.standingOnLeaves()).size() >= 3) return;
        for (int attempt=0;attempt<150;attempt++) {
            int dx=level.getRandom().nextInt(49)-24, dz=level.getRandom().nextInt(49)-24;
            if (dx*dx+dz*dz<64) continue;
            int x=player.blockPosition().getX()+dx,z=player.blockPosition().getZ()+dz;
            if (!level.hasChunk(x>>4,z>>4)) continue;
            int y=level.getHeight(Heightmap.Types.MOTION_BLOCKING,x,z); BlockPos pos=new BlockPos(x,y,z);
            var biome = level.getBiome(pos);
            if ((!biome.is(BiomeTags.IS_JUNGLE) && !biome.is(BiomeTags.IS_SAVANNA)) || !level.getBlockState(pos.below()).is(net.minecraft.tags.BlockTags.LEAVES)) continue;
            Monkey monkey=ModEntities.MONKEY.create(level,EntitySpawnReason.NATURAL); if(monkey==null)return;
            monkey.setPos(x+0.5,y,z+0.5);
            if(level.noCollision(monkey) && level.addFreshEntity(monkey)) return;
            monkey.discard();
        }
    }
    private static <T extends Mob> void ensureLand(ServerLevel level, ServerPlayer player, EntityType<T> type) {
        if (level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(48), e -> e.isAlive() && e.getType() == type).size() >= 2) return;
        for (int attempt = 0; attempt < 80; attempt++) {
            int dx = level.getRandom().nextInt(57) - 28, dz = level.getRandom().nextInt(57) - 28;
            if (dx * dx + dz * dz < 12 * 12 || dx * dx + dz * dz > 28 * 28) continue;
            int x = player.blockPosition().getX() + dx, z = player.blockPosition().getZ() + dz;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getBiome(pos).is(BiomeTags.IS_SAVANNA) || !level.getFluidState(pos).isEmpty()
                    || !level.canSeeSky(pos)
                    || !level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) continue;
            T animal = type.create(level, EntitySpawnReason.NATURAL);
            if (animal == null) return;
            animal.setPos(x + 0.5, y, z + 0.5);
            if (level.noCollision(animal) && level.addFreshEntity(animal)) return;
            animal.discard();
        }
    }
    private static void ensureSeals(ServerLevel level, ServerPlayer player) {
        if (level.getEntitiesOfClass(Seal.class, player.getBoundingBox().inflate(48), Seal::isAlive).size() >= 4) return;
        for (int attempt = 0; attempt < 30; attempt++) {
            int dx = level.getRandom().nextInt(49) - 24, dz = level.getRandom().nextInt(49) - 24;
            if (dx * dx + dz * dz < 8 * 8 || dx * dx + dz * dz > 24 * 24) continue;
            int x = player.blockPosition().getX() + dx, z = player.blockPosition().getZ() + dz;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int y = level.getSeaLevel() - 2;
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getBiome(pos).is(BiomeTags.IS_OCEAN) || !level.getFluidState(pos).is(FluidTags.WATER)
                    || !level.getFluidState(pos.above()).is(FluidTags.WATER)) continue;
            Seal seal = ModEntities.SEAL.create(level, EntitySpawnReason.NATURAL);
            if (seal == null) return;
            seal.setPos(x + 0.5, y, z + 0.5);
            if (level.noCollision(seal) && level.addFreshEntity(seal)) return;
            seal.discard();
        }
    }
}
