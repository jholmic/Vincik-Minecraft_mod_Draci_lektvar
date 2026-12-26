package cz.vincik.dracilektvar.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Temporary green fire burns its wooden support; the dragon's fire cloud applies damage. */
public class GreenFireBlock extends Block {
	public static final int BURN_DELAY_TICKS = 100;
	private static final BooleanProperty BURNED = BooleanProperty.create("burned");
	public GreenFireBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BURNED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BURNED);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(BURNED)) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			return;
		}
		BlockPos woodPos = pos.below();
		BlockState wood = level.getBlockState(woodPos);
		if (level.canSpreadFireAround(pos) && (wood.is(BlockTags.LOGS) || wood.is(BlockTags.PLANKS)
			|| wood.is(BlockTags.WOODEN_STAIRS) || wood.is(BlockTags.WOODEN_SLABS)
			|| wood.is(BlockTags.WOODEN_FENCES) || wood.is(BlockTags.WOODEN_DOORS)
			|| wood.is(BlockTags.WOODEN_TRAPDOORS) || wood.is(BlockTags.WOODEN_SHELVES))) {
			level.destroyBlock(woodPos, false);
		}
		level.setBlock(pos, state.setValue(BURNED, true), 3);
		level.scheduleTick(pos, this, 200);
	}
}
