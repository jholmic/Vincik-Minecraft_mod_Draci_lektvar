package cz.vincik.dracilektvar.menu;
import cz.vincik.dracilektvar.DraciLektvar;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FountainMenu extends AbstractContainerMenu {
    public static final ExtendedMenuType<FountainMenu, BlockPos> TYPE = Registry.register(BuiltInRegistries.MENU,
        DraciLektvar.id("fountain"), new ExtendedMenuType<>(FountainMenu::new, BlockPos.STREAM_CODEC));
    public static void init() { }
    private final Container tank;
    public FountainMenu(int id, Inventory inventory, BlockPos pos) { this(id, inventory, new SimpleContainer(1)); }
    public FountainMenu(int id, Inventory inventory, Container tank) {
        super(TYPE, id); this.tank = tank;
        addSlot(new Slot(tank, 0, 80, 35, Slot.Section.INPUT) { @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.WATER_BUCKET); } });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 83 + row * 18, Slot.Section.INVENTORY));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 141, Slot.Section.HOTBAR));
    }
    @Override public boolean stillValid(Player player) { return tank.stillValid(player); }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index == 0 ? !moveItemStackTo(stack, 1, slots.size(), true) : !stack.is(Items.WATER_BUCKET) || !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged(); return original;
    }
}
