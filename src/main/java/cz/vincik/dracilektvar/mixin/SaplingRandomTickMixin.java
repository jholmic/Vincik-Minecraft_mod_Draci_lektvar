package cz.vincik.dracilektvar.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class SaplingRandomTickMixin {
    @Unique private static final ThreadLocal<Boolean> draci_lektvar$extraSaplingTick = ThreadLocal.withInitial(() -> false);

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void draci_lektvar$growSaplingAgain(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (draci_lektvar$extraSaplingTick.get()) return;
        BlockState original = (BlockState) (Object) this;
        if (!(original.is(BlockTags.SAPLINGS) || original.is(Blocks.MANGROVE_PROPAGULE) || original.is(Blocks.BAMBOO_SAPLING))) return;
        BlockState current = level.getBlockState(pos);
        if (!current.is(original.getBlock())) return;
        draci_lektvar$extraSaplingTick.set(true);
        try { current.randomTick(level, pos, random); }
        finally { draci_lektvar$extraSaplingTick.remove(); }
    }
}
