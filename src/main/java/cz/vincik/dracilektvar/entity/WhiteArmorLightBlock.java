package cz.vincik.dracilektvar.entity;

import cz.vincik.dracilektvar.WhiteArmorLight;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** An invisible, self-cleaning light which preserves air, cave air and source water. */
public class WhiteArmorLightBlock extends LightBlock {
    public static final BooleanProperty CAVE_AIR = BooleanProperty.create("cave_air");
    public WhiteArmorLightBlock(BlockBehaviour.Properties properties) { super(properties); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder); builder.add(CAVE_AIR);
    }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (WhiteArmorLight.renewed(level, pos)) level.scheduleTick(pos, this, 20);
        else removeLight(level, pos, state);
    }
    public static void removeLight(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof WhiteArmorLightBlock)) return;
        level.setBlock(pos, state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState()
            : state.getValue(CAVE_AIR) ? Blocks.CAVE_AIR.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
    }
}