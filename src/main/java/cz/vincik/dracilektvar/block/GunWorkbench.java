package cz.vincik.dracilektvar.block;

import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.menu.GunWorkbenchMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class GunWorkbench extends HorizontalDirectionalBlock {
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    private static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK, DraciLektvar.id("gun_workbench"));
    public static final GunWorkbench BLOCK = Registry.register(BuiltInRegistries.BLOCK, KEY,
        new GunWorkbench(BlockBehaviour.Properties.of().setId(KEY).strength(2.5F)));
    private GunWorkbench(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT));
    }
    public static void init() { }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, PART); }
    private static Direction side(BlockState state) {
        Direction right = state.getValue(FACING).getClockWise();
        return state.getValue(PART) == BedPart.FOOT ? right : right.getOpposite();
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos other = context.getClickedPos().relative(side(state));
        return context.getLevel().getWorldBorder().isWithinBounds(other) && context.getLevel().getBlockState(other).canBeReplaced(context) ? state : null;
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.relative(side(state)), state.setValue(PART, BedPart.HEAD), 3);
    }
    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (direction == side(state) && (!neighbor.is(this) || neighbor.getValue(PART) == state.getValue(PART)
                || neighbor.getValue(FACING) != state.getValue(FACING))) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(new ExtendedMenuProvider<BlockPos>() {
                @Override public BlockPos getScreenOpeningData(ServerPlayer viewer) { return pos; }
                @Override public Component getDisplayName() { return Component.translatable("container.draci_lektvar.gun_workbench"); }
                @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player viewer) {
                    return new GunWorkbenchMenu(id, inventory, pos);
                }
            });
        }
        return InteractionResult.SUCCESS;
    }
}
