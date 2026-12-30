package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.GrownTreeLogs;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TreeFeature.class)
public abstract class TreeFeatureMixin {
    @Inject(method = {"lambda$place$0", "lambda$place$1", "lambda$place$2"}, at = @At("TAIL"))
    private static void draci_lektvar$recordLog(Set<BlockPos> placed, WorldGenLevel level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (state.is(BlockTags.LOGS)) GrownTreeLogs.capture(pos);
    }
}
