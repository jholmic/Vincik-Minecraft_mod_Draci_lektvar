package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.GrownTreeLogs;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class GrownLogChunkMixin {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void draci_lektvar$forgetChangedLog(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> ci) {
        BlockState old = ci.getReturnValue();
        if (old != null && old != state) GrownTreeLogs.forget((AttachmentTarget) this, pos);
    }
}
