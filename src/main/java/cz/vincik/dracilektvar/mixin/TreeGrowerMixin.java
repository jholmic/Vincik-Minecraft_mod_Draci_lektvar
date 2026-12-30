package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.GrownTreeLogs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TreeGrower.class)
public abstract class TreeGrowerMixin {
    @Inject(method = "growTree", at = @At("HEAD"))
    private void draci_lektvar$begin(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> ci) { GrownTreeLogs.begin(); }
    @Inject(method = "growTree", at = @At("RETURN"))
    private void draci_lektvar$finish(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random, CallbackInfoReturnable<Boolean> ci) { GrownTreeLogs.finish(level, ci.getReturnValue()); }
}
