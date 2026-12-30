package cz.vincik.dracilektvar.block;

import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.menu.FountainMenu;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Fountain extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK, DraciLektvar.id("fountain"));
    public static final Fountain BLOCK = Registry.register(BuiltInRegistries.BLOCK, KEY,
        new Fountain(BlockBehaviour.Properties.of().setId(KEY).strength(3.5F)));
    public static final BlockEntityType<Tank> TANK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
        DraciLektvar.id("fountain"), new BlockEntityType<>(Tank::new, Set.of(BLOCK)));
    public static void init() { FountainMenu.init(); }
    private Fountain(Properties properties) { super(properties); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite()); }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Tank(pos, state); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof Tank tank) player.openMenu(tank);
        return InteractionResult.SUCCESS;
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, TANK, Tank::tickServer);
    }
    public static final class Tank extends BaseContainerBlockEntity implements net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<BlockPos> {
        private NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
        private int pulseTicks;
        public Tank(BlockPos pos, BlockState state) { super(TANK, pos, state); }
        @Override public BlockPos getScreenOpeningData(net.minecraft.server.level.ServerPlayer player) { return worldPosition; }
        @Override public int getContainerSize() { return 1; }
        @Override protected NonNullList<ItemStack> getItems() { return items; }
        @Override protected void setItems(NonNullList<ItemStack> value) { items = value; }
        @Override protected Component getDefaultName() { return Component.translatable("container.draci_lektvar.fountain"); }
        @Override protected AbstractContainerMenu createMenu(int id, Inventory inventory) { return new FountainMenu(id, inventory, this); }
        @Override protected void loadAdditional(ValueInput input) { super.loadAdditional(input); items = NonNullList.withSize(1, ItemStack.EMPTY); ContainerHelper.loadAllItems(input, items); }
        @Override protected void saveAdditional(ValueOutput output) { super.saveAdditional(output); ContainerHelper.saveAllItems(output, items); }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(Items.WATER_BUCKET); }
        @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            if (level instanceof ServerLevel server) Containers.dropContents(server, pos, this);
            super.preRemoveSideEffects(pos, state);
        }
        static void tickServer(Level world, BlockPos pos, BlockState state, Tank tank) {
            if (!(world instanceof ServerLevel level)) return;
            if (level.hasNeighborSignal(pos)) tank.pulseTicks = 10;
            else if (tank.pulseTicks > 0) tank.pulseTicks--;
            if (tank.pulseTicks <= 0 || !tank.getItem(0).is(Items.WATER_BUCKET) || level.getGameTime() % 2 != 0) return;
            Direction direction = state.getValue(FACING);
            Vec3 axis = Vec3.atLowerCornerOf(direction.getUnitVec3i());
            Vec3 start = Vec3.atCenterOf(pos).add(axis.scale(0.55));
            Set<Player> pushed = new java.util.HashSet<>();
            for (int i = 0; i < 16; i++) {
                double t = i / 4.0;
                Vec3 point = start.add(axis.scale(t)).add(0, -0.035 * t * t, 0);
                BlockPos at = BlockPos.containing(point);
                if (!level.isLoaded(at) || !level.getBlockState(at).getCollisionShape(level, at).isEmpty()) break;
                level.sendParticles(ParticleTypes.SPLASH, point.x, point.y, point.z, 3, 0.10, 0.10, 0.10, 0.02);
                for (Player target : level.getEntitiesOfClass(Player.class, new AABB(point, point).inflate(0.55), p -> !p.isSpectator())) {
                    if (!pushed.add(target)) continue;
                    Vec3 velocity = target.getDeltaMovement();
                    target.setDeltaMovement(velocity.add(axis.scale(0.10)));
                    target.syncVelocity = true;
                    target.resetFallDistance();
                }
            }
        }
    }
}
